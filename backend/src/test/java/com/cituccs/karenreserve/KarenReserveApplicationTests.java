package com.cituccs.karenreserve;

import com.cituccs.karenreserve.entity.*;
import com.cituccs.karenreserve.repository.*;
import com.cituccs.karenreserve.service.ReservationService;
import com.cituccs.karenreserve.service.ReservationService.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.math.BigDecimal;
import java.util.List;
import java.net.*;
import java.net.http.*;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={
    "spring.datasource.url=jdbc:h2:mem:karenreserve;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.seed-demo-data=false"
})
class KarenReserveApplicationTests {
    @Autowired ReservationService service;
    @Autowired RestaurantTableRepository tables;
    @Autowired MenuItemRepository menu;
    @Autowired UserRepository users;
    @LocalServerPort int port;

    @Test
    void restApiWorkflow() throws Exception {
        HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
        String base = "http://localhost:" + port + "/api";
        HttpResponse<String> blocked = client.send(HttpRequest.newBuilder(URI.create(base+"/table-reservations")).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(401, blocked.statusCode());
        HttpResponse<String> signedIn = client.send(HttpRequest.newBuilder(URI.create(base+"/register"))
            .header("Content-Type","application/json")
            .POST(HttpRequest.BodyPublishers.ofString("""
                {"fullName":"API Tester","email":"api@example.com","password":"password123"}
                """)).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,signedIn.statusCode(),signedIn.body());
        assertFalse(signedIn.body().contains("passwordHash"));
        RestaurantTable table = new RestaurantTable(); table.setTableNumber(99); table.setCapacity(4);
        Long tid=tables.save(table).getId();
        LocalDate date=LocalDate.now(ZoneId.of("Asia/Manila")).plusDays(2);
        String body=String.format("""
            {"tableId":%d,"reservationDate":"%s","reservationTime":"12:00:00","partySize":2,"contactNumber":"09123456789"}
            """,tid,date);
        HttpResponse<String> booked=client.send(HttpRequest.newBuilder(URI.create(base+"/table-reservations"))
            .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,booked.statusCode(),booked.body());
        assertTrue(booked.body().contains(date.toString()),booked.body());
        assertTrue(booked.body().contains("12:00"),booked.body());
        HttpResponse<String> myBookings=client.send(HttpRequest.newBuilder(URI.create(base+"/table-reservations")).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,myBookings.statusCode());
        assertTrue(myBookings.body().contains("CONFIRMED"));
    }

    @Test
    void reservationWorkflow() {
        Account a = service.register(new Registration("Demo Customer", "demo@example.com", "password123"));
        Account b = service.register(new Registration("Other Customer", "other@example.com", "password123"));
        assertEquals(a.id(), service.login(new Login(a.email(), "password123")).id());
        assertNotEquals("password123", users.findById(a.id()).orElseThrow().getPasswordHash());
        assertThrows(ResponseStatusException.class, () -> service.login(new Login(a.email(), "wrong")));
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(1); table.setCapacity(4); final Long tid=tables.save(table).getId();
        MenuItem item = new MenuItem();
        item.setName("Test Meal"); item.setCategory("Mains"); item.setPrice(new BigDecimal("100.00")); item.setAvailablePortions(5);
        final Long mid=menu.save(item).getId();
        LocalDate date=LocalDate.now(ZoneId.of("Asia/Manila")).plusDays(1);
        TableInput slot = new TableInput(tid,date,LocalTime.of(12,0),4,"09123456789");
        assertThrows(ResponseStatusException.class, () -> service.saveTable(a.id(),null,new TableInput(tid,date,LocalTime.NOON,5,"09123456789")));
        TableView booked = service.saveTable(a.id(),null,slot);
        assertEquals("CONFIRMED", booked.status());
        assertThrows(ResponseStatusException.class, () -> service.saveTable(b.id(),null,slot));
        assertThrows(ResponseStatusException.class, () -> service.cancelTable(b.id(),booked.id()));
        assertEquals(0,service.tableReservations(b.id()).size());
        assertEquals(1,service.tableReservations(a.id()).size());
        assertThrows(ResponseStatusException.class, () -> service.saveFood(b.id(),null,new FoodInput(booked.id(),date,List.of(new FoodLine(mid,1)))));
        assertThrows(ResponseStatusException.class, () -> service.saveFood(a.id(),null,new FoodInput(booked.id(),date,List.of(new FoodLine(mid,6)))));
        FoodView placed = service.saveFood(a.id(),null,new FoodInput(booked.id(),date,List.of(new FoodLine(mid,2))));
        assertEquals(3,menu.findById(mid).orElseThrow().getAvailablePortions());
        assertEquals(new BigDecimal("200.00"),placed.total());
        assertThrows(ResponseStatusException.class, () -> service.cancelTable(a.id(),booked.id()));
        FoodView edited = service.saveFood(a.id(),placed.id(),new FoodInput(booked.id(),date,List.of(new FoodLine(mid,4))));
        assertEquals(4,edited.items().get(0).quantity());
        assertEquals(1,menu.findById(mid).orElseThrow().getAvailablePortions());
        assertEquals("CANCELLED",service.cancelFood(a.id(),placed.id()).status());
        assertEquals(5,menu.findById(mid).orElseThrow().getAvailablePortions());
        service.cancelFood(a.id(),placed.id());
        assertEquals(5,menu.findById(mid).orElseThrow().getAvailablePortions());
        assertEquals("CANCELLED",service.cancelTable(a.id(),booked.id()).status());
        assertEquals("CONFIRMED",service.saveTable(b.id(),null,slot).status());
        FoodView standalone=service.saveFood(b.id(),null,new FoodInput(null,date,List.of(new FoodLine(mid,1))));
        assertNull(standalone.tableReservationId());
        assertEquals(4,menu.findById(mid).orElseThrow().getAvailablePortions());
    }
}
