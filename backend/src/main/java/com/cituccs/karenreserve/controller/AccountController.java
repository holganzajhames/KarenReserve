package com.cituccs.karenreserve.controller;

import com.cituccs.karenreserve.entity.*;
import com.cituccs.karenreserve.service.ReservationService;
import com.cituccs.karenreserve.service.ReservationService.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Handles the HTTP requests for Account operations. */
@RestController
@RequestMapping("/api")
public class AccountController {
    private final ReservationService service;
    public AccountController(ReservationService service) { this.service = service; }

    private Long uid(HttpSession session) { return (Long) session.getAttribute("userId"); }
    private Account signIn(Account account, HttpServletRequest request) {
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        request.getSession(true).setAttribute("userId", account.id());
        return account;
    }

    @PostMapping("/register")
    public Account register(@RequestBody Registration input, HttpServletRequest request) {
        return signIn(service.register(input), request);
    }
    @PostMapping("/login")
    public Account login(@RequestBody Login input, HttpServletRequest request) {
        return signIn(service.login(input), request);
    }
    @GetMapping("/me")
    public Account me(HttpSession session) { return service.current(uid(session)); }
    @PostMapping("/logout")
    public Map<String,String> logout(HttpSession session) { session.invalidate(); return Map.of("message", "Signed out."); }

}
