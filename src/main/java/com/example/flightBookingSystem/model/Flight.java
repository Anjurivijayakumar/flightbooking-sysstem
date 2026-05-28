package com.example.flightBookingSystem.model;

//import java.sql.Time;

public class Flight {
    private Long flight_nunber;
    private String source;
    private String destination;
    private String departure_time;
    private String arrival_time;
    private Double price;
    // Constructors
    public Flight() {}
    
    public Flight(Long flight_number,  String source, String destination, String arrival_time, String departure_time, Double price) {
        this.flight_nunber = flight_number;
        this.source = source;
        this.destination = destination;
        this.departure_time = departure_time;
        this.arrival_time = arrival_time;
        this.price = price;
        
    }

    // Getters and Setters
    public Long getFlight_number() { return flight_nunber; }
    public void setFlight_number(Long flight_number) { this.flight_nunber = flight_number; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getDeparture_time() { return departure_time; }
    public void setDeparture_time(String departure_time) { this.departure_time = departure_time; }
    public String getArrival_time() { return arrival_time; }
    public void setArrival_time(String arrival_time) { this.arrival_time = arrival_time; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    
}
