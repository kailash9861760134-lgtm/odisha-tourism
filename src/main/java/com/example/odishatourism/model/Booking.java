package com.example.odishatourism.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String passengerName;
    private String source;
    private String destination;
    private String vehicleMode; // BUS, CAR, BIKE
    private Double priceCalculated;
    private String bookingDate;
    private String pnr;
    private String username;
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getVehicleMode() { return vehicleMode; }
    public void setVehicleMode(String vehicleMode) { this.vehicleMode = vehicleMode; }
    public Double getPriceCalculated() { return priceCalculated; }
    public void setPriceCalculated(Double priceCalculated) { this.priceCalculated = priceCalculated; }
    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }
    public String getPnr() { return pnr; }
    public void setPnr(String pnr) { this.pnr = pnr; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
