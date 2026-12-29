package com.busconnect.payment.repository;

import com.busconnect.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBookingId(Long bookingId);
    Optional<Payment> findByPnrIgnoreCase(String pnr);
    List<Payment> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String userEmail);
    List<Payment> findAllByOrderByCreatedAtDesc();
}
