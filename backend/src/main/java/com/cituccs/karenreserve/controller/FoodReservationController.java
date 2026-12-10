package com.cituccs.karenreserve.controller;

import com.cituccs.karenreserve.entity.*;
import com.cituccs.karenreserve.service.ReservationService;
import com.cituccs.karenreserve.service.ReservationService.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Handles the HTTP requests for FoodReservation operations. */
@RestController
@RequestMapping("/api")
public class FoodReservationController {
    private final ReservationService service;
    public FoodReservationController(ReservationService service) { this.service = service; }

    private Long uid(HttpSession session) { return (Long) session.getAttribute("userId"); }
    @GetMapping("/food-reservations")
    public List<FoodView> foodReservations(HttpSession session) { return service.foodReservations(uid(session)); }
    @PostMapping("/food-reservations")
    public FoodView createFood(@RequestBody FoodInput body, HttpSession session) { return service.saveFood(uid(session), null, body); }
    @PutMapping("/food-reservations/{id}")
    public FoodView updateFood(@PathVariable Long id, @RequestBody FoodInput body, HttpSession session) { return service.saveFood(uid(session), id, body); }
    @DeleteMapping("/food-reservations/{id}")
    public FoodView cancelFood(@PathVariable Long id, HttpSession session) { return service.cancelFood(uid(session), id); }

}
