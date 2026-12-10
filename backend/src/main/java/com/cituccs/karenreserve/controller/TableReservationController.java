package com.cituccs.karenreserve.controller;

import com.cituccs.karenreserve.entity.*;
import com.cituccs.karenreserve.service.ReservationService;
import com.cituccs.karenreserve.service.ReservationService.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Handles the HTTP requests for TableReservation operations. */
@RestController
@RequestMapping("/api")
public class TableReservationController {
    private final ReservationService service;
    public TableReservationController(ReservationService service) { this.service = service; }

    private Long uid(HttpSession session) { return (Long) session.getAttribute("userId"); }
    @GetMapping("/table-reservations")
    public List<TableView> tableReservations(HttpSession session) { return service.tableReservations(uid(session)); }
    @PostMapping("/table-reservations")
    public TableView createTable(@RequestBody TableInput body, HttpSession session) { return service.saveTable(uid(session), null, body); }
    @PutMapping("/table-reservations/{id}")
    public TableView updateTable(@PathVariable Long id, @RequestBody TableInput body, HttpSession session) { return service.saveTable(uid(session), id, body); }
    @DeleteMapping("/table-reservations/{id}")
    public TableView cancelTable(@PathVariable Long id, HttpSession session) { return service.cancelTable(uid(session), id); }

}
