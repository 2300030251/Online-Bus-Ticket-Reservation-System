package com.busconnect.bus.controller;

import com.busconnect.bus.dto.BusDtos.*;
import com.busconnect.bus.service.BusCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Bus Catalog & Schedules", description = "Search Buses, Manage Fleet, Routes, Schedules & Seat Inventory")
public class BusCatalogController {

    private final BusCatalogService service;

    public BusCatalogController(BusCatalogService service) {
        this.service = service;
    }

    @GetMapping("/api/buses/health")
    public Map<String, String> health() {
        return Map.of("service", "bus-service", "status", "UP");
    }

    @GetMapping("/api/buses/cities")
    @Operation(summary = "List all supported cities")
    public List<String> cities() {
        return service.listCities();
    }

    @GetMapping({"/api/buses/search", "/api/schedules/search"})
    @Operation(summary = "Search available bus schedules by route, date, and optional busType")
    public List<ScheduleResponse> search(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String busType
    ) {
        return service.searchSchedules(source, destination, date, busType);
    }

    // Operators
    @GetMapping("/api/operators")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public List<OperatorResponse> listOperators() {
        return service.listOperators();
    }

    @PostMapping("/api/operators")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<OperatorResponse> createOperator(
            @Valid @RequestBody OperatorRequest req, Authentication auth
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createOperator(req, auth.getName()));
    }

    // Buses
    @GetMapping("/api/buses")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public List<BusResponse> listBuses() {
        return service.listBuses();
    }

    @GetMapping("/api/buses/{id}")
    public BusResponse getBus(@PathVariable Long id) {
        return service.getBusById(id);
    }

    @PostMapping("/api/buses")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<BusResponse> createBus(@Valid @RequestBody BusRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createBus(req));
    }

    @PutMapping("/api/buses/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public BusResponse updateBus(@PathVariable Long id, @Valid @RequestBody BusRequest req) {
        return service.updateBus(id, req);
    }

    @DeleteMapping("/api/buses/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public Map<String, String> deleteBus(@PathVariable Long id) {
        service.deleteBus(id);
        return Map.of("message", "Bus deactivated");
    }

    // Routes
    @GetMapping("/api/routes")
    public List<RouteResponse> listRoutes() {
        return service.listRoutes();
    }

    @PostMapping("/api/routes")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<RouteResponse> createRoute(@Valid @RequestBody RouteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRoute(req));
    }

    // Schedules
    @GetMapping("/api/schedules")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public List<ScheduleResponse> listSchedules() {
        return service.listSchedules();
    }

    @GetMapping("/api/schedules/{id}")
    public ScheduleResponse getSchedule(@PathVariable Long id) {
        return service.getScheduleById(id);
    }

    @PostMapping("/api/schedules")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ResponseEntity<ScheduleResponse> createSchedule(@Valid @RequestBody ScheduleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createSchedule(req));
    }

    @PatchMapping("/api/schedules/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    public ScheduleResponse updateScheduleStatus(@PathVariable Long id, @Valid @RequestBody ScheduleStatusRequest req) {
        return service.updateScheduleStatus(id, req.status());
    }

    // Seats
    @GetMapping("/api/schedules/{id}/seats")
    public List<SeatResponse> getSeats(@PathVariable Long id) {
        return service.getSeats(id);
    }

    @PostMapping("/api/schedules/{id}/seats/lock")
    public SeatActionResponse lockSeats(@PathVariable Long id, @Valid @RequestBody SeatActionRequest req) {
        return service.lockSeats(id, req);
    }

    @PostMapping("/api/schedules/{id}/seats/confirm")
    public SeatActionResponse confirmSeats(@PathVariable Long id, @Valid @RequestBody SeatActionRequest req) {
        return service.confirmSeats(id, req);
    }

    @PostMapping("/api/schedules/{id}/seats/release")
    public SeatActionResponse releaseSeats(@PathVariable Long id, @Valid @RequestBody SeatActionRequest req) {
        return service.releaseSeats(id, req);
    }
}
