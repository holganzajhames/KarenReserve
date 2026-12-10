package com.cituccs.karenreserve.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="menu_items")
public class MenuItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name="menu_item_id")
    private Long id;

    @Column(nullable=false,length=100)
    private String name;

    @Column(nullable=false,length=50)
    private String category;

    @Column(nullable=false,precision=10,scale=2)
    private BigDecimal price;

    @Column(nullable=false)
    private Integer availablePortions;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getAvailablePortions() {
        return availablePortions;
    }

    public void setAvailablePortions(Integer availablePortions) {
        this.availablePortions = availablePortions;
    }
}
