package com.busconnect.payment.controller;

import com.busconnect.payment.dto.PaymentDtos.*;
import com.busconnect.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Simulated Local Payment Checkout & Refund Processing")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "payment-service", "status", "UP");
    }

    @PostMapping("/process")
    @Operation(summary = "Process simulated payment (UPI, CREDIT_CARD, DEBIT_CARD, NET_BANKING, WALLET)")
    public PaymentResponse process(@Valid @RequestBody ProcessPaymentRequest req, Authentication auth) {
        return service.processPayment(req, auth.getName());
    }

    @PostMapping("/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Manually trigger refund for a booking (ADMIN)")
    public PaymentResponse refund(@Valid @RequestBody RefundRequest req) {
        return service.processRefund(req.bookingId(), req.refundAmount(), req.reason());
    }

    @GetMapping("/my")
    public List<PaymentResponse> myPayments(Authentication auth) {
        return service.getMyPayments(auth.getName());
    }

    @GetMapping("/booking/{bookingId}")
    public PaymentResponse byBooking(@PathVariable Long bookingId) {
        return service.getByBookingId(bookingId);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public List<PaymentResponse> allPayments() {
        return service.listAll();
    }
}
