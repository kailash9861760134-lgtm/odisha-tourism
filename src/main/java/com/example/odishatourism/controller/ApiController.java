package com.example.odishatourism.controller;

import com.example.odishatourism.model.*;
import com.example.odishatourism.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class ApiController {

    @Autowired private DistrictRepository districtRepo;
    @Autowired private PackageTourRepository packageTourRepo;
    @Autowired private MessageRepository messageRepo;
    @Autowired private BookingRepository bookingRepo;
    @Autowired private UserRepository userRepo;

    @GetMapping("/districts")
    public List<District> getDistricts() {
        return districtRepo.findAll();
    }

    @GetMapping("/tours")
    public List<PackageTour> getTours() {
        return packageTourRepo.findAll();
    }

    @PostMapping("/contact")
    public ResponseEntity<?> addMessage(@RequestBody Message message) {
        messageRepo.save(message);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Feedback submitted successfully"));
    }

    @PostMapping("/book")
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        LocalDate date = LocalDate.now();
        booking.setBookingDate(date.toString());
        
        District src = districtRepo.findByName(booking.getSource());
        District dest = districtRepo.findByName(booking.getDestination());
        
        double basePrice = 500.0;
        if (src != null && dest != null) {
            double distanceKm = calculateDistance(src.getLat(), src.getLng(), dest.getLat(), dest.getLng());
            double ratePerKm = 5.0; // default for BUS
            if(booking.getVehicleMode() != null) {
                switch(booking.getVehicleMode().toUpperCase()) {
                    case "BUS": ratePerKm = 5.0; break;
                    case "BIKE": ratePerKm = 3.0; break;
                    case "CAR": ratePerKm = 15.0; break;
                }
            }
            basePrice = distanceKm * ratePerKm;
            if(basePrice < 50.0) basePrice = 50.0; // minimum fare
        }
        
        // Dynamic 15% weekend pricing logic
        java.time.DayOfWeek day = date.getDayOfWeek();
        if(day == java.time.DayOfWeek.SATURDAY || day == java.time.DayOfWeek.SUNDAY) {
            basePrice = basePrice * 1.15;
        }
        
        booking.setPriceCalculated(Math.round(basePrice * 100.0) / 100.0);
        booking.setPnr("PNR" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        Booking saved = bookingRepo.save(booking);
        return ResponseEntity.ok(saved);
    }
    
    @GetMapping("/mybookings")
    public ResponseEntity<?> getMyBookings(@RequestParam String username) {
        return ResponseEntity.ok(bookingRepo.findByUsername(username));
    }
    
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User newUser) {
        if(userRepo.findByUsername(newUser.getUsername()) != null) {
            return ResponseEntity.status(400).body(Map.of("status", "error", "message", "Username already exists"));
        }
        userRepo.save(newUser);
        return ResponseEntity.ok(Map.of("status", "success"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginUser) {
        User user = userRepo.findByUsername(loginUser.getUsername());
        if(user != null && user.getPassword().equals(loginUser.getPassword())) {
            return ResponseEntity.ok(Map.of("status", "success"));
        }
        return ResponseEntity.status(401).body(Map.of("status", "error", "message", "Invalid credentials"));
    }

    // Haversine Distance Calculator
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the earth in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c; // distance in km
    }

    // Admin Endpoints
    @GetMapping("/admin/bookings")
    public ResponseEntity<?> getAllBookings() {
        return ResponseEntity.ok(bookingRepo.findAll());
    }

    @GetMapping("/admin/messages")
    public ResponseEntity<?> getAllMessages() {
        return ResponseEntity.ok(messageRepo.findAll());
    }

    @PostMapping("/admin/tour")
    public ResponseEntity<?> addPackageTour(@RequestBody PackageTour tour) {
        try {
            PackageTour saved = packageTourRepo.save(tour);
            return ResponseEntity.ok(Map.of("status", "success", "tour", saved));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}
