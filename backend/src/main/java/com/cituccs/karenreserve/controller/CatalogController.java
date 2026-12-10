package com.cituccs.karenreserve.controller;

import com.cituccs.karenreserve.entity.*;
import com.cituccs.karenreserve.service.ReservationService;
import com.cituccs.karenreserve.service.ReservationService.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Handles the HTTP requests for Catalog operations. */
@RestController
@RequestMapping("/api")
public class CatalogController {
    private final ReservationService service;
    public CatalogController(ReservationService service) { this.service = service; }

    private Long uid(HttpSession session) { return (Long) session.getAttribute("userId"); }
    @GetMapping("/tables")
    public List<RestaurantTable> tables() { return service.tables(); }
    @GetMapping("/menu")
    public List<MenuItem> menu() { return service.menu(); }

    @PostMapping("/admin/tables")
    public RestaurantTable addTable(@RequestBody TableCatalogInput body, HttpSession session) { return service.saveCatalogTable(uid(session), null, body); }
    @PutMapping("/admin/tables/{id}")
    public RestaurantTable editTable(@PathVariable Long id, @RequestBody TableCatalogInput body, HttpSession session) { return service.saveCatalogTable(uid(session), id, body); }
    @PostMapping("/admin/menu")
    public MenuItem addMenu(@RequestBody MenuCatalogInput body, HttpSession session) { return service.saveCatalogMenu(uid(session), null, body); }
    @PutMapping("/admin/menu/{id}")
    public MenuItem editMenu(@PathVariable Long id, @RequestBody MenuCatalogInput body, HttpSession session) { return service.saveCatalogMenu(uid(session), id, body); }
}
