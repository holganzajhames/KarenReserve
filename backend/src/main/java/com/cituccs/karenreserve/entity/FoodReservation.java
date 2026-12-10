package com.cituccs.karenreserve.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name="food_reservations")
public class FoodReservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name="food_reservation_id")
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="user_id")
    private User user;

    @ManyToOne @JoinColumn(name="table_reservation_id")
    private TableReservation tableReservation;

    @Column(nullable=false)
    private LocalDate reservationDate;

    @Column(nullable=false,length=20)
    private String status;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public TableReservation getTableReservation() {
        return tableReservation;
    }

    public void setTableReservation(TableReservation tableReservation) {
        this.tableReservation = tableReservation;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
