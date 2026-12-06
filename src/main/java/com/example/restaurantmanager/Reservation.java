package com.example.restaurantmanager;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations", schema = "ergasia")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long reservationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private DiningTable diningTable;

    @Column(name = "reservation_type", nullable = false)
    private String reservationType;

    @Column(name = "reservation_datetime", nullable = false)
    private LocalDateTime reservationDateTime;

    @Column(name = "reservation_end", nullable = false)
    private LocalDateTime reservationEnd;

    @Column(name = "number_of_people", nullable = false)
    private Integer numberOfPeople;

    @Column(name = "status", nullable = false)
    private String status;

    public Reservation() {
    }

    public Long getReservationId() {
        return reservationId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public DiningTable getDiningTable() {
        return diningTable;
    }

    public String getReservationType() {
        return reservationType;
    }

    public LocalDateTime getReservationDateTime() {
        return reservationDateTime;
    }

    public LocalDateTime getReservationEnd() {
        return reservationEnd;
    }

    public Integer getNumberOfPeople() {
        return numberOfPeople;
    }

    public String getStatus() {
        return status;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setDiningTable(DiningTable diningTable) {
        this.diningTable = diningTable;
    }

    public void setReservationType(String reservationType) {
        this.reservationType = reservationType;
    }

    public void setReservationDateTime(LocalDateTime reservationDateTime) {
        this.reservationDateTime = reservationDateTime;
    }

    public void setReservationEnd(LocalDateTime reservationEnd) {
        this.reservationEnd = reservationEnd;
    }

    public void setNumberOfPeople(Integer numberOfPeople) {
        this.numberOfPeople = numberOfPeople;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}