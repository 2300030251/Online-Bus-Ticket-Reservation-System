package com.busconnect.booking.service;

import com.busconnect.booking.client.BusServiceClient;
import com.busconnect.booking.dto.BookingDtos.*;
import com.busconnect.booking.entity.Booking;
import com.busconnect.booking.entity.BookingPassenger;
import com.busconnect.booking.kafka.BookingEventPublisher;
import com.busconnect.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    private static final BigDecimal GST_RATE = new BigDecimal("0.05"); // 5% GST

    private final BookingRepository bookingRepo;
    private final BusServiceClient busClient;
    private final BookingEventPublisher eventPublisher;

    public BookingService(
            BookingRepository bookingRepo,
            BusServiceClient busClient,
            BookingEventPublisher eventPublisher
    ) {
        this.bookingRepo = bookingRepo;
        this.busClient = busClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest req, Long userId, String userEmail, String authHeader) {
        Map<String, Object> schedule = busClient.getSchedule(req.scheduleId());
        if (schedule == null) {
            throw new IllegalArgumentException("Selected schedule not found");
        }

        List<String> seats = req.passengers().stream()
                .map(p -> p.seatNumber().trim().toUpperCase())
                .distinct()
                .toList();
        if (seats.size() != req.passengers().size()) {
            throw new IllegalArgumentException("Duplicate seat numbers are not allowed in a single booking");
        }

        String pnr = generatePnr();
        BigDecimal baseFare = busClient.lockSeats(req.scheduleId(), seats, pnr, authHeader);
        BigDecimal tax = baseFare.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = baseFare.add(tax).setScale(2, RoundingMode.HALF_UP);

        Booking booking = new Booking();
        booking.setPnr(pnr);
        booking.setUserId(userId);
        booking.setUserEmail(userEmail.toLowerCase());
        booking.setScheduleId(req.scheduleId());
        booking.setBusName(asString(schedule.get("busName")));
        booking.setBusNumber(asString(schedule.get("busNumber")));
        booking.setOperatorName(asString(schedule.get("operatorName")));
        booking.setSourceCity(asString(schedule.get("sourceCity")));
        booking.setDestinationCity(asString(schedule.get("destinationCity")));
        booking.setTravelDate(parseDate(schedule.get("travelDate")));
        booking.setDepartureTime(parseTime(schedule.get("departureTime")));
        booking.setArrivalTime(parseTime(schedule.get("arrivalTime")));
        booking.setBoardingPoint(req.boardingPoint());
        booking.setDroppingPoint(req.droppingPoint());
        booking.setSeatNumbers(String.join(",", seats));
        booking.setSeatCount(seats.size());
        booking.setBaseFare(baseFare);
        booking.setTaxAmount(tax);
        booking.setTotalAmount(total);
        booking.setStatus("PENDING_PAYMENT");
        booking.setPaymentStatus("PENDING");
        booking.setRefundStatus("NONE");
        booking.setRefundAmount(BigDecimal.ZERO);

        List<BookingPassenger> passengers = new ArrayList<>();
        for (PassengerInput p : req.passengers()) {
            BookingPassenger bp = new BookingPassenger();
            bp.setBooking(booking);
            bp.setSeatNumber(p.seatNumber().trim().toUpperCase());
            bp.setFullName(p.fullName().trim());
            bp.setAge(p.age());
            bp.setGender(p.gender().trim().toUpperCase());
            passengers.add(bp);
        }
        booking.setPassengers(passengers);

        Booking saved = bookingRepo.save(booking);
        eventPublisher.publishBookingCreated(saved);
        return toResponse(saved);
    }

    @Transactional
    public BookingResponse confirmBooking(Long bookingId) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if ("CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
            return toResponse(booking);
        }
        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");
        Booking saved = bookingRepo.save(booking);
        try {
            busClient.confirmSeats(saved.getScheduleId(), splitSeats(saved.getSeatNumbers()), saved.getPnr());
        } catch (Exception ex) {
            log.warn("Could not confirm seats immediately in bus-service for PNR {}: {}", saved.getPnr(), ex.getMessage());
        }
        eventPublisher.publishBookingConfirmed(saved);
        return toResponse(saved);
    }

    @Transactional
    public void handlePaymentFailed(Long bookingId) {
        bookingRepo.findById(bookingId).ifPresent(booking -> {
            if ("CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
                return;
            }
            booking.setStatus("PAYMENT_FAILED");
            booking.setPaymentStatus("FAILED");
            bookingRepo.save(booking);
            try {
                busClient.releaseSeats(booking.getScheduleId(), splitSeats(booking.getSeatNumbers()), booking.getPnr());
            } catch (Exception ex) {
                log.warn("Could not release seats after payment failure for PNR {}: {}", booking.getPnr(), ex.getMessage());
            }
        });
    }

    @Transactional
    public void handleRefundProcessed(Long bookingId, BigDecimal refundAmount) {
        bookingRepo.findById(bookingId).ifPresent(booking -> {
            booking.setRefundStatus("REFUNDED");
            if (refundAmount != null) {
                booking.setRefundAmount(refundAmount);
            }
            bookingRepo.save(booking);
        });
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String requesterEmail, boolean isAdmin, CancelBookingRequest req) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!isAdmin && !booking.getUserEmail().equalsIgnoreCase(requesterEmail)) {
            throw new SecurityException("You can only cancel your own bookings");
        }
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalArgumentException("This booking is already cancelled");
        }

        BigDecimal refund = BigDecimal.ZERO;
        if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
            refund = calculateRefundAmount(booking.getTotalAmount(), booking.getTravelDate(), booking.getDepartureTime());
            booking.setRefundStatus(refund.compareTo(BigDecimal.ZERO) > 0 ? "PENDING" : "NONE");
        }
        booking.setStatus("CANCELLED");
        booking.setRefundAmount(refund);
        booking.setCancellationReason(req != null && req.reason() != null ? req.reason().trim() : "Cancelled by user");
        booking.setCancelledAt(LocalDateTime.now());

        Booking saved = bookingRepo.save(booking);
        try {
            busClient.releaseSeats(saved.getScheduleId(), splitSeats(saved.getSeatNumbers()), saved.getPnr());
        } catch (Exception ex) {
            log.warn("Could not release seats in bus-service for cancelled PNR {}: {}", saved.getPnr(), ex.getMessage());
        }
        eventPublisher.publishBookingCancelled(saved);
        return toResponse(saved);
    }

    public BigDecimal calculateRefundAmount(BigDecimal totalAmount, LocalDate travelDate, LocalTime departureTime) {
        if (totalAmount == null || travelDate == null || departureTime == null) {
            return BigDecimal.ZERO;
        }
        LocalDateTime departure = LocalDateTime.of(travelDate, departureTime);
        long hours = Duration.between(LocalDateTime.now(), departure).toHours();
        BigDecimal multiplier;
        if (hours >= 24) {
            multiplier = new BigDecimal("0.90");
        } else if (hours >= 12) {
            multiplier = new BigDecimal("0.75");
        } else if (hours >= 6) {
            multiplier = new BigDecimal("0.50");
        } else if (hours > 0) {
            multiplier = new BigDecimal("0.25");
        } else {
            multiplier = BigDecimal.ZERO;
        }
        return totalAmount.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String email) {
        return bookingRepo.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getById(Long id, String email, boolean privileged) {
        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!privileged && !booking.getUserEmail().equalsIgnoreCase(email)) {
            throw new SecurityException("Access denied to this booking");
        }
        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse getByPnr(String pnr) {
        return toResponse(bookingRepo.findByPnrIgnoreCase(pnr.trim())
                .orElseThrow(() -> new IllegalArgumentException("No booking found for PNR: " + pnr)));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    private String generatePnr() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder("BC");
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private List<String> splitSeats(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private String asString(Object o) { return o != null ? String.valueOf(o) : null; }

    private LocalDate parseDate(Object o) {
        return o != null ? LocalDate.parse(String.valueOf(o)) : null;
    }

    private LocalTime parseTime(Object o) {
        if (o == null) return null;
        String s = String.valueOf(o);
        return LocalTime.parse(s.length() > 8 ? s.substring(0, 8) : s);
    }

    private BookingResponse toResponse(Booking b) {
        List<PassengerResponse> passengers = b.getPassengers().stream()
                .map(p -> new PassengerResponse(p.getId(), p.getSeatNumber(), p.getFullName(), p.getAge(), p.getGender()))
                .toList();
        return new BookingResponse(
                b.getId(), b.getPnr(), b.getUserId(), b.getUserEmail(), b.getScheduleId(),
                b.getBusName(), b.getBusNumber(), b.getOperatorName(),
                b.getSourceCity(), b.getDestinationCity(), b.getTravelDate(),
                b.getDepartureTime(), b.getArrivalTime(),
                b.getBoardingPoint(), b.getDroppingPoint(),
                splitSeats(b.getSeatNumbers()), b.getSeatCount(),
                b.getBaseFare(), b.getTaxAmount(), b.getTotalAmount(),
                b.getStatus(), b.getPaymentStatus(), b.getRefundStatus(), b.getRefundAmount(),
                b.getCancellationReason(), b.getCancelledAt(), b.getCreatedAt(), passengers
        );
    }
}
