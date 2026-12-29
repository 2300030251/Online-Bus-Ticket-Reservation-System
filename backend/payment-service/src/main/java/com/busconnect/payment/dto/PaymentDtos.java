package com.busconnect.payment.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDtos {

    public record ProcessPaymentRequest(
            @NotNull Long bookingId,
            @NotBlank String pnr,
            @NotNull @DecimalMin("1.00") BigDecimal amount,
            @NotBlank String paymentMethod,
            boolean simulateFailure
    ) {}

    public record RefundRequest(
            @NotNull Long bookingId,
            @NotNull @DecimalMin("0.01") BigDecimal refundAmount,
            String reason
    ) {}

    public record PaymentResponse(
            Long id, Long bookingId, String pnr, String userEmail,
            String transactionRef, BigDecimal amount, String currency,
            String paymentMethod, String status, String gatewayNote,
            BigDecimal refundAmount, String refundRef,
            LocalDateTime paidAt, LocalDateTime refundedAt, LocalDateTime createdAt
    ) {}
}
