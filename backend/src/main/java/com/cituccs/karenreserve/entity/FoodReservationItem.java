package com.cituccs.karenreserve.entity;

import jakarta.persistence.*;

@Entity
@Table(name="food_reservation_items")
public class FoodReservationItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name="item_id")
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="food_reservation_id")
    private FoodReservation foodReservation;

    @ManyToOne(optional=false) @JoinColumn(name="menu_item_id")
    private MenuItem menuItem;

    @Column(nullable=false)
    private Integer quantity;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FoodReservation getFoodReservation() {
        return foodReservation;
    }

    public void setFoodReservation(FoodReservation foodReservation) {
        this.foodReservation = foodReservation;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public void setMenuItem(MenuItem menuItem) {
        this.menuItem = menuItem;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
