package com.busconnect.bus.config;

import com.busconnect.bus.entity.*;
import com.busconnect.bus.repository.*;
import com.busconnect.bus.service.BusCatalogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class BusDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(BusDataSeeder.class);

    private final BusOperatorRepository operatorRepo;
    private final BusRepository busRepo;
    private final RouteRepository routeRepo;
    private final ScheduleRepository scheduleRepo;
    private final BusCatalogService catalogService;

    public BusDataSeeder(
            BusOperatorRepository operatorRepo,
            BusRepository busRepo,
            RouteRepository routeRepo,
            ScheduleRepository scheduleRepo,
            BusCatalogService catalogService
    ) {
        this.operatorRepo = operatorRepo;
        this.busRepo = busRepo;
        this.routeRepo = routeRepo;
        this.scheduleRepo = scheduleRepo;
        this.catalogService = catalogService;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedCatalogIdempotent() {
        log.info("Ensuring BusConnect demo operators, buses, bi-directional routes & 14-day live schedules exist...");

        BusOperator deccan = getOrCreateOperator("Deccan Travels", "operator@busconnect.local", "deccan@busconnect.local", "9848011122", "TS-OP-2026-001", 4.7);
        BusOperator southern = getOrCreateOperator("Southern Express", "operator@busconnect.local", "southern@busconnect.local", "9840011223", "KA-OP-2026-002", 4.5);
        BusOperator western = getOrCreateOperator("Western Star Lines", "operator@busconnect.local", "western@busconnect.local", "9820011334", "MH-OP-2026-003", 4.6);

        Bus b1 = getOrCreateBus(deccan, "TS09BC1001", "Deccan Royal Volvo 9600", "VOLVO_MULTI_AXLE", 30, "DOUBLE", "WiFi,AC,Charging Point,Blanket,Water Bottle,Live Tracking");
        Bus b2 = getOrCreateBus(deccan, "TS09BC1002", "Deccan Night Rider Sleeper", "AC_SLEEPER", 30, "DOUBLE", "AC,Charging Point,Blanket,Reading Light,Pillow");
        Bus b3 = getOrCreateBus(southern, "KA01BC2001", "Southern Glide Semi-Sleeper", "AC_SEATER", 40, "SINGLE", "AC,Charging Point,Water Bottle,Live Tracking");
        Bus b4 = getOrCreateBus(southern, "KA01BC2002", "Southern Comfort Sleeper", "NON_AC_SLEEPER", 24, "DOUBLE", "Charging Point,Reading Light,Water Bottle");
        Bus b5 = getOrCreateBus(western, "MH12BC3001", "Western Luxury Express", "AC_SEATER", 36, "SINGLE", "WiFi,AC,Snacks,Charging Point,Live Tracking");
        Bus b6 = getOrCreateBus(western, "RJ14BC3002", "Pink City Volvo Cruiser", "VOLVO_MULTI_AXLE", 32, "SINGLE", "WiFi,AC,Water Bottle,Charging Point,CCTV");

        // Core bi-directional routes across India
        Route hydBlr = getOrCreateRoute("Hyderabad", "Bengaluru", 570, 540, "Ameerpet,Gachibowli,LB Nagar,Shamshabad", "Hebbal,Majestic,Electronic City,Silk Board");
        Route blrHyd = getOrCreateRoute("Bengaluru", "Hyderabad", 570, 540, "Electronic City,Silk Board,Majestic,Hebbal", "Shamshabad,LB Nagar,Ameerpet,Gachibowli");

        Route hydChe = getOrCreateRoute("Hyderabad", "Chennai", 630, 600, "Kukatpally,Ameerpet,LB Nagar", "Koyambedu,Guindy,Velachery,Tambaram");
        Route cheHyd = getOrCreateRoute("Chennai", "Hyderabad", 630, 600, "Tambaram,Velachery,Guindy,Koyambedu", "LB Nagar,Ameerpet,Kukatpally");

        Route blrChe = getOrCreateRoute("Bengaluru", "Chennai", 350, 390, "Majestic,Madiwala,Electronic City", "Poonamallee,Koyambedu,Guindy");
        Route cheBlr = getOrCreateRoute("Chennai", "Bengaluru", 350, 390, "Guindy,Koyambedu,Poonamallee", "Electronic City,Madiwala,Majestic");

        Route mumPun = getOrCreateRoute("Mumbai", "Pune", 150, 210, "Dadar,Thane,Vashi,Panvel", "Wakad,Hinjewadi,Shivaji Nagar,Swargate");
        Route punMum = getOrCreateRoute("Pune", "Mumbai", 150, 210, "Swargate,Shivaji Nagar,Hinjewadi,Wakad", "Panvel,Vashi,Thane,Dadar");

        Route delJpr = getOrCreateRoute("Delhi", "Jaipur", 280, 330, "Kashmere Gate,Dhaula Kuan,Gurgaon", "Sindhi Camp,Narayan Singh Circle,Vaishali Nagar");
        Route jprDel = getOrCreateRoute("Jaipur", "Delhi", 280, 330, "Vaishali Nagar,Narayan Singh Circle,Sindhi Camp", "Gurgaon,Dhaula Kuan,Kashmere Gate");

        // Additional popular intercity pairs (both directions)
        Route hydVja = getOrCreateRoute("Hyderabad", "Vijayawada", 275, 300, "Ameerpet,LB Nagar,Uppal", "Benz Circle,PNBS,Auto Nagar");
        Route vjaHyd = getOrCreateRoute("Vijayawada", "Hyderabad", 275, 300, "Auto Nagar,PNBS,Benz Circle", "Uppal,LB Nagar,Ameerpet");

        Route hydVtz = getOrCreateRoute("Hyderabad", "Visakhapatnam", 620, 690, "Kukatpally,Ameerpet,LB Nagar", "Gajuwaka,Maddilapalem,RTC Complex");
        Route vtzHyd = getOrCreateRoute("Visakhapatnam", "Hyderabad", 620, 690, "RTC Complex,Maddilapalem,Gajuwaka", "LB Nagar,Ameerpet,Kukatpally");

        Route hydPun = getOrCreateRoute("Hyderabad", "Pune", 560, 540, "Kukatpally,Gachibowli,Patancheru", "Hadapsar,Wakad,Swargate");
        Route punHyd = getOrCreateRoute("Pune", "Hyderabad", 560, 540, "Swargate,Wakad,Hadapsar", "Patancheru,Gachibowli,Kukatpally");

        Route hydMum = getOrCreateRoute("Hyderabad", "Mumbai", 710, 780, "Ameerpet,Kukatpally,Gachibowli", "Panvel,Vashi,Thane,Dadar");
        Route mumHyd = getOrCreateRoute("Mumbai", "Hyderabad", 710, 780, "Dadar,Thane,Vashi,Panvel", "Gachibowli,Kukatpally,Ameerpet");

        Route blrMys = getOrCreateRoute("Bengaluru", "Mysuru", 145, 195, "Majestic,Satellite Bus Stand,Kengeri", "Columbia Asia,Suburban Bus Stand");
        Route mysBlr = getOrCreateRoute("Mysuru", "Bengaluru", 145, 195, "Suburban Bus Stand,Columbia Asia", "Kengeri,Satellite Bus Stand,Majestic");

        Route mumGoa = getOrCreateRoute("Mumbai", "Goa", 590, 660, "Borivali,Dadar,Vashi,Panvel", "Mapusa,Panjim,Margao");
        Route goaMum = getOrCreateRoute("Goa", "Mumbai", 590, 660, "Margao,Panjim,Mapusa", "Panvel,Vashi,Dadar,Borivali");

        Route cheMdu = getOrCreateRoute("Chennai", "Madurai", 460, 480, "Koyambedu,Guindy,Tambaram", "Mattuthavani,Periyar Bus Stand");
        Route mduChe = getOrCreateRoute("Madurai", "Chennai", 460, 480, "Periyar Bus Stand,Mattuthavani", "Tambaram,Guindy,Koyambedu");

        LocalDate today = LocalDate.now();
        int created = 0;
        for (int day = 0; day < 14; day++) {
            LocalDate date = today.plusDays(day);
            created += ensureSchedule(b1, hydBlr, date, LocalTime.of(21, 30), LocalTime.of(6, 30), BigDecimal.valueOf(1250));
            created += ensureSchedule(b2, hydBlr, date, LocalTime.of(22, 15), LocalTime.of(7, 15), BigDecimal.valueOf(1050));
            created += ensureSchedule(b3, hydBlr, date, LocalTime.of(14, 0), LocalTime.of(23, 0), BigDecimal.valueOf(850));

            created += ensureSchedule(b1, blrHyd, date, LocalTime.of(21, 0), LocalTime.of(6, 0), BigDecimal.valueOf(1200));
            created += ensureSchedule(b4, blrHyd, date, LocalTime.of(22, 30), LocalTime.of(7, 30), BigDecimal.valueOf(720));

            created += ensureSchedule(b2, hydChe, date, LocalTime.of(20, 30), LocalTime.of(6, 30), BigDecimal.valueOf(1150));
            created += ensureSchedule(b1, cheHyd, date, LocalTime.of(21, 0), LocalTime.of(7, 0), BigDecimal.valueOf(1180));
            created += ensureSchedule(b3, cheHyd, date, LocalTime.of(19, 30), LocalTime.of(5, 30), BigDecimal.valueOf(890));

            created += ensureSchedule(b3, blrChe, date, LocalTime.of(7, 0), LocalTime.of(13, 30), BigDecimal.valueOf(680));
            created += ensureSchedule(b4, blrChe, date, LocalTime.of(22, 0), LocalTime.of(4, 30), BigDecimal.valueOf(590));
            created += ensureSchedule(b3, cheBlr, date, LocalTime.of(8, 0), LocalTime.of(14, 30), BigDecimal.valueOf(690));
            created += ensureSchedule(b2, cheBlr, date, LocalTime.of(22, 15), LocalTime.of(4, 45), BigDecimal.valueOf(820));

            created += ensureSchedule(b5, mumPun, date, LocalTime.of(8, 30), LocalTime.of(12, 0), BigDecimal.valueOf(480));
            created += ensureSchedule(b5, mumPun, date, LocalTime.of(17, 30), LocalTime.of(21, 0), BigDecimal.valueOf(520));
            created += ensureSchedule(b5, punMum, date, LocalTime.of(7, 0), LocalTime.of(10, 30), BigDecimal.valueOf(470));
            created += ensureSchedule(b6, punMum, date, LocalTime.of(18, 30), LocalTime.of(22, 0), BigDecimal.valueOf(540));

            created += ensureSchedule(b6, delJpr, date, LocalTime.of(7, 30), LocalTime.of(13, 0), BigDecimal.valueOf(760));
            created += ensureSchedule(b6, delJpr, date, LocalTime.of(18, 0), LocalTime.of(23, 30), BigDecimal.valueOf(820));
            created += ensureSchedule(b6, jprDel, date, LocalTime.of(6, 30), LocalTime.of(12, 0), BigDecimal.valueOf(750));
            created += ensureSchedule(b5, jprDel, date, LocalTime.of(17, 0), LocalTime.of(22, 30), BigDecimal.valueOf(690));

            created += ensureSchedule(b3, hydVja, date, LocalTime.of(6, 0), LocalTime.of(11, 0), BigDecimal.valueOf(580));
            created += ensureSchedule(b2, hydVja, date, LocalTime.of(22, 45), LocalTime.of(4, 0), BigDecimal.valueOf(750));
            created += ensureSchedule(b3, vjaHyd, date, LocalTime.of(7, 30), LocalTime.of(12, 30), BigDecimal.valueOf(590));
            created += ensureSchedule(b1, vjaHyd, date, LocalTime.of(22, 0), LocalTime.of(3, 15), BigDecimal.valueOf(790));

            created += ensureSchedule(b1, hydVtz, date, LocalTime.of(19, 0), LocalTime.of(6, 30), BigDecimal.valueOf(1350));
            created += ensureSchedule(b2, vtzHyd, date, LocalTime.of(19, 30), LocalTime.of(7, 0), BigDecimal.valueOf(1290));

            created += ensureSchedule(b2, hydPun, date, LocalTime.of(20, 0), LocalTime.of(5, 0), BigDecimal.valueOf(1090));
            created += ensureSchedule(b2, punHyd, date, LocalTime.of(20, 30), LocalTime.of(5, 30), BigDecimal.valueOf(1090));

            created += ensureSchedule(b1, hydMum, date, LocalTime.of(18, 30), LocalTime.of(7, 30), BigDecimal.valueOf(1450));
            created += ensureSchedule(b1, mumHyd, date, LocalTime.of(18, 0), LocalTime.of(7, 0), BigDecimal.valueOf(1450));

            created += ensureSchedule(b3, blrMys, date, LocalTime.of(9, 0), LocalTime.of(12, 15), BigDecimal.valueOf(390));
            created += ensureSchedule(b3, mysBlr, date, LocalTime.of(16, 0), LocalTime.of(19, 15), BigDecimal.valueOf(390));

            created += ensureSchedule(b5, mumGoa, date, LocalTime.of(20, 0), LocalTime.of(7, 0), BigDecimal.valueOf(1280));
            created += ensureSchedule(b5, goaMum, date, LocalTime.of(20, 30), LocalTime.of(7, 30), BigDecimal.valueOf(1280));

            created += ensureSchedule(b4, cheMdu, date, LocalTime.of(21, 15), LocalTime.of(5, 15), BigDecimal.valueOf(740));
            created += ensureSchedule(b4, mduChe, date, LocalTime.of(21, 30), LocalTime.of(5, 30), BigDecimal.valueOf(740));
        }
        log.info("BusConnect catalog ready ({} routes, {} schedules, {} newly added).", routeRepo.count(), scheduleRepo.count(), created);
    }

    private BusOperator getOrCreateOperator(String name, String ownerEmail, String email, String phone, String license, double rating) {
        return operatorRepo.findByCompanyNameIgnoreCase(name).orElseGet(() -> {
            BusOperator op = new BusOperator();
            op.setCompanyName(name);
            op.setOwnerEmail(ownerEmail);
            op.setContactEmail(email);
            op.setContactPhone(phone);
            op.setLicenseNumber(license);
            op.setRating(BigDecimal.valueOf(rating));
            op.setStatus("ACTIVE");
            return operatorRepo.save(op);
        });
    }

    private Bus getOrCreateBus(BusOperator op, String number, String name, String type, int seats, String layout, String amenities) {
        return busRepo.findByBusNumberIgnoreCase(number).orElseGet(() -> {
            Bus b = new Bus();
            b.setOperator(op);
            b.setBusNumber(number);
            b.setBusName(name);
            b.setBusType(type);
            b.setTotalSeats(seats);
            b.setDeckLayout(layout);
            b.setAmenities(amenities);
            b.setActive(true);
            return busRepo.save(b);
        });
    }

    private Route getOrCreateRoute(String src, String dst, int km, int mins, String boarding, String dropping) {
        return routeRepo.findBySourceCityIgnoreCaseAndDestinationCityIgnoreCase(src, dst).orElseGet(() -> {
            Route r = new Route();
            r.setSourceCity(src);
            r.setDestinationCity(dst);
            r.setDistanceKm(km);
            r.setDurationMinutes(mins);
            r.setBoardingPoints(boarding);
            r.setDroppingPoints(dropping);
            return routeRepo.save(r);
        });
    }

    private int ensureSchedule(Bus bus, Route route, LocalDate date, LocalTime dep, LocalTime arr, BigDecimal fare) {
        if (scheduleRepo.existsByBusIdAndRouteIdAndTravelDateAndDepartureTime(bus.getId(), route.getId(), date, dep)) {
            return 0;
        }
        Schedule s = new Schedule();
        s.setBus(bus);
        s.setRoute(route);
        s.setTravelDate(date);
        s.setDepartureTime(dep);
        s.setArrivalTime(arr);
        s.setFare(fare);
        s.setAvailableSeats(bus.getTotalSeats());
        s.setStatus("SCHEDULED");
        Schedule saved = scheduleRepo.save(s);
        catalogService.generateSeatsForSchedule(saved);
        return 1;
    }
}
