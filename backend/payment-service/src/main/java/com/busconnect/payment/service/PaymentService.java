package com.busconnect.payment.service;

import com.busconnect.payment.dto.PaymentDtos.*;
import com.busconnect.payment.entity.Payment;
import com.busconnect.payment.kafka.PaymentEventPublisher;
import com.busconnect.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final PaymentEventPublisher eventPublisher;

    public PaymentService(PaymentRepository paymentRepo, PaymentEventPublisher eventPublisher) {
        this.paymentRepo = paymentRepo;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void recordPendingPayment(Long bookingId, String pnr, String userEmail, BigDecimal amount) {
        if (paymentRepo.findByBookingId(bookingId).isPresent()) {
            return;
        }
        Payment p = new Payment();
        p.setBookingId(bookingId);
        p.setPnr(pnr);
        p.setUserEmail(userEmail.toLowerCase());
        p.setTransactionRef(generateRef("TXN"));
        p.setAmount(amount);
        p.setCurrency("INR");
        p.setPaymentMethod("PENDING");
        p.setStatus("INITIATED");
        p.setGatewayNote("Awaiting checkout payment");
        paymentRepo.save(p);
    }

    @Transactional
    public PaymentResponse processPayment(ProcessPaymentRequest req, String userEmail) {
        Payment payment = paymentRepo.findByBookingId(req.bookingId())
                .orElseGet(() -> {
                    Payment p = new Payment();
                    p.setBookingId(req.bookingId());
                    p.setPnr(req.pnr().trim().toUpperCase());
                    p.setUserEmail(userEmail.toLowerCase());
                    p.setTransactionRef(generateRef("TXN"));
                    p.setCurrency("INR");
                    return p;
                });

        if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
            return toResponse(payment);
        }

        payment.setAmount(req.amount());
        payment.setPaymentMethod(req.paymentMethod().trim().toUpperCase());
        if (req.simulateFailure()) {
            payment.setStatus("FAILED");
            payment.setGatewayNote("Simulated payment failure (demo toggle)");
            Payment saved = paymentRepo.save(payment);
            eventPublisher.publishFailed(saved);
            return toResponse(saved);
        }

        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        payment.setGatewayNote("Authorized via local simulated gateway (" + payment.getPaymentMethod() + ")");
        Payment saved = paymentRepo.save(payment);
        eventPublisher.publishCompleted(saved);
        return toResponse(saved);
    }

    @Transactional
    public PaymentResponse processRefund(Long bookingId, BigDecimal refundAmount, String reason) {
        Payment payment = paymentRepo.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Payment record not found for booking " + bookingId));
        if (!"SUCCESS".equalsIgnoreCase(payment.getStatus()) && !"REFUNDED".equalsIgnoreCase(payment.getStatus())) {
            throw new IllegalArgumentException("Only successful payments can be refunded");
        }
        if ("REFUNDED".equalsIgnoreCase(payment.getStatus())) {
            return toResponse(payment);
        }
        payment.setStatus("REFUNDED");
        payment.setRefundAmount(refundAmount);
        payment.setRefundRef(generateRef("RFD"));
        payment.setRefundedAt(LocalDateTime.now());
        payment.setGatewayNote(reason != null && !reason.isBlank() ? reason : "Refund processed after cancellation");
        Payment saved = paymentRepo.save(payment);
        eventPublisher.publishRefunded(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String email) {
        return paymentRepo.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByBookingId(Long bookingId) {
        return toResponse(paymentRepo.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found")));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listAll() {
        return paymentRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    private String generateRef(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getBookingId(), p.getPnr(), p.getUserEmail(),
                p.getTransactionRef(), p.getAmount(), p.getCurrency(),
                p.getPaymentMethod(), p.getStatus(), p.getGatewayNote(),
                p.getRefundAmount(), p.getRefundRef(), p.getPaidAt(),
                p.getRefundedAt(), p.getCreatedAt()
        );
    }
}
