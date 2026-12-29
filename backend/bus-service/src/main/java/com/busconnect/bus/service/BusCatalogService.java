package com.busconnect.bus.service;

import com.busconnect.bus.dto.BusDtos.*;
import com.busconnect.bus.entity.*;
import com.busconnect.bus.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BusCatalogService {

    private final BusOperatorRepository operatorRepo;
    private final BusRepository busRepo;
    private final RouteRepository routeRepo;
    private final ScheduleRepository scheduleRepo;
    private final SeatInventoryRepository seatRepo;

    public BusCatalogService(
            BusOperatorRepository operatorRepo,
            BusRepository busRepo,
            RouteRepository routeRepo,
            ScheduleRepository scheduleRepo,
            SeatInventoryRepository seatRepo
    ) {
        this.operatorRepo = operatorRepo;
        this.busRepo = busRepo;
        this.routeRepo = routeRepo;
        this.scheduleRepo = scheduleRepo;
        this.seatRepo = seatRepo;
    }

    // ---------- Operators ----------
    @Transactional(readOnly = true)
    public List<OperatorResponse> listOperators() {
        return operatorRepo.findAll().stream().map(this::toOperatorResponse).toList();
    }

    @Transactional
    public OperatorResponse createOperator(OperatorRequest req, String ownerEmail) {
        BusOperator op = new BusOperator();
        op.setCompanyName(req.companyName().trim());
        op.setOwnerEmail(ownerEmail);
        op.setContactEmail(req.contactEmail().trim().toLowerCase());
        op.setContactPhone(req.contactPhone());
        op.setLicenseNumber(req.licenseNumber());
        op.setRating(BigDecimal.valueOf(4.5));
        op.setStatus("ACTIVE");
        return toOperatorResponse(operatorRepo.save(op));
    }

    // ---------- Buses ----------
    @Transactional(readOnly = true)
    public List<BusResponse> listBuses() {
        return busRepo.findAll().stream().map(this::toBusResponse).toList();
    }

    @Transactional(readOnly = true)
    public BusResponse getBusById(Long id) {
        return toBusResponse(busRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bus not found")));
    }

    @Transactional
    public BusResponse createBus(BusRequest req) {
        BusOperator operator = operatorRepo.findById(req.operatorId())
                .orElseThrow(() -> new IllegalArgumentException("Operator not found"));
        if (busRepo.findByBusNumberIgnoreCase(req.busNumber().trim()).isPresent()) {
            throw new IllegalArgumentException("Bus number already exists");
        }
        Bus bus = new Bus();
        bus.setOperator(operator);
        bus.setBusNumber(req.busNumber().trim().toUpperCase());
        bus.setBusName(req.busName().trim());
        bus.setBusType(req.busType().trim().toUpperCase());
        bus.setTotalSeats(req.totalSeats());
        bus.setDeckLayout(req.deckLayout() != null && !req.deckLayout().isBlank()
                ? req.deckLayout().trim().toUpperCase()
                : (req.busType().toUpperCase().contains("SLEEPER") ? "DOUBLE" : "SINGLE"));
        bus.setAmenities(req.amenities());
        bus.setActive(true);
        return toBusResponse(busRepo.save(bus));
    }

    @Transactional
    public BusResponse updateBus(Long id, BusRequest req) {
        Bus bus = busRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Bus not found"));
        BusOperator operator = operatorRepo.findById(req.operatorId())
                .orElseThrow(() -> new IllegalArgumentException("Operator not found"));
        bus.setOperator(operator);
        bus.setBusName(req.busName().trim());
        bus.setBusType(req.busType().trim().toUpperCase());
        bus.setTotalSeats(req.totalSeats());
        if (req.deckLayout() != null && !req.deckLayout().isBlank()) {
            bus.setDeckLayout(req.deckLayout().trim().toUpperCase());
        }
        bus.setAmenities(req.amenities());
        return toBusResponse(busRepo.save(bus));
    }

    @Transactional
    public void deleteBus(Long id) {
        Bus bus = busRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Bus not found"));
        bus.setActive(false);
        busRepo.save(bus);
    }

    // ---------- Routes ----------
    @Transactional(readOnly = true)
    public List<RouteResponse> listRoutes() {
        return routeRepo.findAll().stream().map(this::toRouteResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<String> listCities() {
        Set<String> cities = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Route r : routeRepo.findAll()) {
            cities.add(r.getSourceCity());
            cities.add(r.getDestinationCity());
        }
        return new ArrayList<>(cities);
    }

    @Transactional
    public RouteResponse createRoute(RouteRequest req) {
        if (routeRepo.findBySourceCityIgnoreCaseAndDestinationCityIgnoreCase(
                req.sourceCity().trim(), req.destinationCity().trim()).isPresent()) {
            throw new IllegalArgumentException("Route already exists between these cities");
        }
        Route r = new Route();
        r.setSourceCity(req.sourceCity().trim());
        r.setDestinationCity(req.destinationCity().trim());
        r.setDistanceKm(req.distanceKm());
        r.setDurationMinutes(req.durationMinutes());
        r.setBoardingPoints(req.boardingPoints());
        r.setDroppingPoints(req.droppingPoints());
        return toRouteResponse(routeRepo.save(r));
    }

    // ---------- Schedules ----------
    @Transactional(readOnly = true)
    public List<ScheduleResponse> listSchedules() {
        return scheduleRepo.findByTravelDateGreaterThanEqualOrderByTravelDateAscDepartureTimeAsc(LocalDate.now().minusDays(1))
                .stream().map(this::toScheduleResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> searchSchedules(String source, String destination, LocalDate travelDate, String busType) {
        String normalizedType = (busType == null || busType.isBlank() || "ALL".equalsIgnoreCase(busType))
                ? null : busType.trim();
        return scheduleRepo.searchSchedules(source.trim(), destination.trim(), travelDate, normalizedType)
                .stream().map(this::toScheduleResponse).toList();
    }

    @Transactional(readOnly = true)
    public ScheduleResponse getScheduleById(Long id) {
        return toScheduleResponse(scheduleRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found")));
    }

    @Transactional
    public ScheduleResponse createSchedule(ScheduleRequest req) {
        Bus bus = busRepo.findById(req.busId()).orElseThrow(() -> new IllegalArgumentException("Bus not found"));
        Route route = routeRepo.findById(req.routeId()).orElseThrow(() -> new IllegalArgumentException("Route not found"));

        Schedule schedule = new Schedule();
        schedule.setBus(bus);
        schedule.setRoute(route);
        schedule.setTravelDate(req.travelDate());
        schedule.setDepartureTime(req.departureTime());
        schedule.setArrivalTime(req.arrivalTime());
        schedule.setFare(req.fare());
        schedule.setAvailableSeats(bus.getTotalSeats());
        schedule.setStatus("SCHEDULED");
        Schedule saved = scheduleRepo.save(schedule);
        generateSeatsForSchedule(saved);
        return toScheduleResponse(saved);
    }

    @Transactional
    public ScheduleResponse updateScheduleStatus(Long id, String status) {
        Schedule schedule = scheduleRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found"));
        schedule.setStatus(status.trim().toUpperCase());
        return toScheduleResponse(scheduleRepo.save(schedule));
    }

    // ---------- Seat Inventory & Locking ----------
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeats(Long scheduleId) {
        if (!scheduleRepo.existsById(scheduleId)) {
            throw new IllegalArgumentException("Schedule not found");
        }
        return seatRepo.findByScheduleIdOrderByDeckAscRowIndexAscColIndexAsc(scheduleId)
                .stream()
                .map(s -> new SeatResponse(s.getId(), s.getSeatNumber(), s.getDeck(),
                        s.getSeatType(), s.getRowIndex(), s.getColIndex(), s.getFare(),
                        effectiveSeatStatus(s)))
                .toList();
    }

    @Transactional
    public SeatActionResponse lockSeats(Long scheduleId, SeatActionRequest req) {
        Schedule schedule = scheduleRepo.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found"));
        if (!"SCHEDULED".equalsIgnoreCase(schedule.getStatus())) {
            throw new IllegalArgumentException("This schedule is not open for booking");
        }

        List<String> requested = req.seatNumbers().stream().map(String::trim).map(String::toUpperCase).distinct().toList();
        List<SeatInventory> seats = seatRepo.findAndLockSeats(scheduleId, requested);
        if (seats.size() != requested.size()) {
            throw new IllegalArgumentException("One or more requested seats do not exist on this bus");
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal totalFare = BigDecimal.ZERO;
        for (SeatInventory seat : seats) {
            boolean isExpiredLock = "LOCKED".equals(seat.getStatus())
                    && seat.getLockedUntil() != null && seat.getLockedUntil().isBefore(now);
            boolean samePnr = req.pnr() != null && req.pnr().equals(seat.getLockedByPnr());
            if (!"AVAILABLE".equals(seat.getStatus()) && !isExpiredLock && !samePnr) {
                throw new IllegalArgumentException("Seat " + seat.getSeatNumber() + " is no longer available");
            }
            seat.setStatus("LOCKED");
            seat.setLockedByPnr(req.pnr());
            seat.setLockedUntil(now.plusMinutes(15));
            totalFare = totalFare.add(seat.getFare());
        }
        seatRepo.saveAll(seats);
        int available = refreshAvailableSeats(schedule);
        return new SeatActionResponse(scheduleId, requested, totalFare, available, "LOCKED", "Seats locked for 15 minutes");
    }

    @Transactional
    public SeatActionResponse confirmSeats(Long scheduleId, SeatActionRequest req) {
        Schedule schedule = scheduleRepo.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found"));
        List<String> requested = req.seatNumbers().stream().map(String::trim).map(String::toUpperCase).distinct().toList();
        List<SeatInventory> seats = seatRepo.findAndLockSeats(scheduleId, requested);

        BigDecimal totalFare = BigDecimal.ZERO;
        for (SeatInventory seat : seats) {
            seat.setStatus("BOOKED");
            seat.setLockedByPnr(req.pnr());
            seat.setLockedUntil(null);
            totalFare = totalFare.add(seat.getFare());
        }
        seatRepo.saveAll(seats);
        int available = refreshAvailableSeats(schedule);
        return new SeatActionResponse(scheduleId, requested, totalFare, available, "BOOKED", "Seats confirmed");
    }

    @Transactional
    public SeatActionResponse releaseSeats(Long scheduleId, SeatActionRequest req) {
        Schedule schedule = scheduleRepo.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found"));
        List<String> requested = req.seatNumbers().stream().map(String::trim).map(String::toUpperCase).distinct().toList();
        List<SeatInventory> seats = seatRepo.findAndLockSeats(scheduleId, requested);

        BigDecimal totalFare = BigDecimal.ZERO;
        for (SeatInventory seat : seats) {
            seat.setStatus("AVAILABLE");
            seat.setLockedByPnr(null);
            seat.setLockedUntil(null);
            totalFare = totalFare.add(seat.getFare());
        }
        seatRepo.saveAll(seats);
        int available = refreshAvailableSeats(schedule);
        return new SeatActionResponse(scheduleId, requested, totalFare, available, "AVAILABLE", "Seats released");
    }

    public void generateSeatsForSchedule(Schedule schedule) {
        Bus bus = schedule.getBus();
        int total = bus.getTotalSeats();
        boolean isDouble = "DOUBLE".equalsIgnoreCase(bus.getDeckLayout());
        List<SeatInventory> list = new ArrayList<>();

        if (isDouble) {
            int perDeck = total / 2;
            int remainder = total % 2;
            addSleeperDeck(list, schedule, "LOWER", "L", perDeck + remainder, schedule.getFare());
            addSleeperDeck(list, schedule, "UPPER", "U", perDeck, schedule.getFare().add(BigDecimal.valueOf(50)));
        } else {
            int cols = 4;
            for (int i = 0; i < total; i++) {
                SeatInventory seat = new SeatInventory();
                seat.setSchedule(schedule);
                seat.setSeatNumber("S" + (i + 1));
                seat.setDeck("LOWER");
                seat.setSeatType("SEATER");
                seat.setRowIndex((i / cols) + 1);
                seat.setColIndex((i % cols) + 1);
                seat.setFare(schedule.getFare());
                seat.setStatus("AVAILABLE");
                list.add(seat);
            }
        }
        seatRepo.saveAll(list);
    }

    private void addSleeperDeck(List<SeatInventory> list, Schedule schedule, String deck, String prefix, int count, BigDecimal fare) {
        int cols = 3; // 2+1 sleeper layout
        for (int i = 0; i < count; i++) {
            SeatInventory seat = new SeatInventory();
            seat.setSchedule(schedule);
            seat.setSeatNumber(prefix + (i + 1));
            seat.setDeck(deck);
            seat.setSeatType("SLEEPER");
            seat.setRowIndex((i / cols) + 1);
            seat.setColIndex((i % cols) + 1);
            seat.setFare(fare);
            seat.setStatus("AVAILABLE");
            list.add(seat);
        }
    }

    private int refreshAvailableSeats(Schedule schedule) {
        long bookedOrLocked = seatRepo.countByScheduleIdAndStatus(schedule.getId(), "BOOKED")
                + seatRepo.countByScheduleIdAndStatus(schedule.getId(), "LOCKED");
        int available = Math.max(0, schedule.getBus().getTotalSeats() - (int) bookedOrLocked);
        schedule.setAvailableSeats(available);
        scheduleRepo.save(schedule);
        return available;
    }

    private String effectiveSeatStatus(SeatInventory seat) {
        if ("LOCKED".equals(seat.getStatus()) && seat.getLockedUntil() != null
                && seat.getLockedUntil().isBefore(LocalDateTime.now())) {
            return "AVAILABLE";
        }
        return seat.getStatus();
    }

    // ---------- Mappers ----------
    private OperatorResponse toOperatorResponse(BusOperator o) {
        return new OperatorResponse(o.getId(), o.getCompanyName(), o.getOwnerEmail(),
                o.getContactEmail(), o.getContactPhone(), o.getLicenseNumber(), o.getRating(), o.getStatus());
    }

    private BusResponse toBusResponse(Bus b) {
        return new BusResponse(b.getId(), b.getOperator().getId(), b.getOperator().getCompanyName(),
                b.getOperator().getRating(), b.getBusNumber(), b.getBusName(), b.getBusType(),
                b.getTotalSeats(), b.getDeckLayout(), b.getAmenities(), b.isActive());
    }

    private RouteResponse toRouteResponse(Route r) {
        return new RouteResponse(r.getId(), r.getSourceCity(), r.getDestinationCity(),
                r.getDistanceKm(), r.getDurationMinutes(), splitPoints(r.getBoardingPoints()),
                splitPoints(r.getDroppingPoints()));
    }

    private ScheduleResponse toScheduleResponse(Schedule s) {
        return new ScheduleResponse(
                s.getId(), s.getBus().getId(), s.getBus().getBusName(), s.getBus().getBusNumber(),
                s.getBus().getBusType(), s.getBus().getDeckLayout(), s.getBus().getAmenities(),
                s.getBus().getOperator().getId(), s.getBus().getOperator().getCompanyName(),
                s.getBus().getOperator().getRating(), s.getRoute().getId(),
                s.getRoute().getSourceCity(), s.getRoute().getDestinationCity(),
                s.getRoute().getDistanceKm(), s.getRoute().getDurationMinutes(),
                splitPoints(s.getRoute().getBoardingPoints()), splitPoints(s.getRoute().getDroppingPoints()),
                s.getTravelDate(), s.getDepartureTime(), s.getArrivalTime(),
                s.getFare(), s.getBus().getTotalSeats(), s.getAvailableSeats(), s.getStatus()
        );
    }

    private List<String> splitPoints(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
