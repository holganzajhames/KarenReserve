package com.cituccs.karenreserve.service;

import com.cituccs.karenreserve.entity.*;
import com.cituccs.karenreserve.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class ReservationService {
    @PersistenceContext private EntityManager entityManager;
    private final UserRepository users;
    private final RestaurantTableRepository tables;
    private final TableReservationRepository bookings;
    private final MenuItemRepository menu;
    private final FoodReservationRepository food;
    private final FoodReservationItemRepository items;

    public ReservationService(UserRepository users, RestaurantTableRepository tables,
        TableReservationRepository bookings, MenuItemRepository menu,
        FoodReservationRepository food, FoodReservationItemRepository items) {
        this.users = users; this.tables = tables; this.bookings = bookings;
        this.menu = menu; this.food = food; this.items = items;
    }

    public record Account(Long id, String fullName, String email, String role) {}
    public record Registration(String fullName, String email, String password) {}
    public record Login(String email, String password) {}
    public record TableInput(Long tableId, LocalDate reservationDate, LocalTime reservationTime,
                             Integer partySize, String contactNumber) {}
    public record TableView(Long id, Long userId, String customer, Long tableId, Integer tableNumber,
                            LocalDate reservationDate, LocalTime reservationTime, Integer partySize,
                            String contactNumber, String status) {}
    public record FoodLine(Long menuItemId, Integer quantity) {}
    public record FoodInput(Long tableReservationId, LocalDate reservationDate, List<FoodLine> items) {}
    public record FoodLineView(Long menuItemId, String name, BigDecimal price, Integer quantity) {}
    public record FoodView(Long id, Long userId, String customer, Long tableReservationId,
                           LocalDate reservationDate, String status, List<FoodLineView> items, BigDecimal total) {}
    public record TableCatalogInput(Integer tableNumber, Integer capacity) {}
    public record MenuCatalogInput(String name, String category, BigDecimal price, Integer availablePortions) {}

    private static final String CONFIRMED = "CONFIRMED";
    private static final String CANCELLED = "CANCELLED";

    private static void require(boolean ok, String message) {
        if (!ok) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
    private static ResponseStatusException missing(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
    private static String email(String value) { return clean(value).toLowerCase(Locale.ROOT); }
    private static LocalDate today() { return LocalDate.now(ZoneId.of("Asia/Manila")); }
    private Account account(User user) { return new Account(user.getId(), user.getFullName(), user.getEmail(), user.getRole()); }

    public Account register(Registration input) {
        String name = clean(input.fullName()), email = email(input.email());
        require(!name.isEmpty() && name.length() <= 100, "Enter a valid full name.");
        require(email.length() <= 150 && email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "Enter a valid email address.");
        require(input.password() != null && input.password().length() >= 8 && input.password().length() <= 128,
                "Password must be 8–128 characters.");
        if (users.findByEmail(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered.");
        User u = new User();
        u.setFullName(name); u.setEmail(email); u.setPasswordHash(Passwords.hash(input.password())); u.setRole("CUSTOMER");
        return account(users.save(u));
    }
    public Account login(Login input) {
        User user = users.findByEmail(email(input.email())).orElse(null);
        if (user == null || input.password() == null || input.password().length() > 128 ||
            !Passwords.matches(input.password(), user.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect email or password.");
        return account(user);
    }
    private User user(Long id) {
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in.");
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }
    public Account current(Long id) { return account(user(id)); }
    private boolean admin(User u) { return "ADMIN".equals(u.getRole()); }
    private void authorize(User u, User owner) {
        if (!admin(u) && !u.getId().equals(owner.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your reservation.");
    }
    private void requireAdmin(Long uid) {
        if (!admin(user(uid))) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
    }
    public List<RestaurantTable> tables() { return tables.findAllByOrderByTableNumberAsc(); }
    public List<MenuItem> menu() { return menu.findAllByOrderByCategoryAscNameAsc(); }

    private TableView tableView(TableReservation r) {
        return new TableView(r.getId(), r.getUser().getId(), r.getUser().getFullName(), r.getRestaurantTable().getId(),
            r.getRestaurantTable().getTableNumber(), r.getReservationDate(), r.getReservationTime(), r.getPartySize(), r.getContactNumber(), r.getStatus());
    }
    public List<TableView> tableReservations(Long uid) {
        User u = user(uid);
        return (admin(u) ? bookings.findAllByOrderByReservationDateDescIdDesc() :
            bookings.findByUserIdOrderByReservationDateDescIdDesc(uid)).stream().map(this::tableView).toList();
    }
    public TableView saveTable(Long uid, Long id, TableInput input) {
        User u = user(uid);
        TableReservation r = id == null ? new TableReservation() :
            bookings.lockById(id).orElseThrow(() -> missing("Table reservation not found."));
        if (id == null) {
            if (admin(u)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Use a customer account to create reservations.");
            r.setUser(u);
        }
        else { authorize(u, r.getUser()); require(!CANCELLED.equals(r.getStatus()), "Cancelled reservations cannot be edited."); }
        require(input.tableId() != null, "Select a table.");
        require(input.reservationDate() != null && !input.reservationDate().isBefore(today()), "Choose today or a future date.");
        require(input.reservationTime() != null && input.reservationTime().getMinute() == 0 &&
            input.reservationTime().getSecond() == 0 && input.reservationTime().getNano() == 0 &&
            input.reservationTime().getHour() >= 10 && input.reservationTime().getHour() <= 20, "Choose an hourly slot from 10 AM to 8 PM.");
        require(!LocalDateTime.of(input.reservationDate(), input.reservationTime()).isBefore(LocalDateTime.now(ZoneId.of("Asia/Manila"))), "Choose a future time.");
        require(input.partySize() != null && input.partySize() > 0, "Enter a positive party size.");
        String contact = clean(input.contactNumber());
        require(contact.matches("[+0-9 ()-]{7,30}") && contact.chars().filter(Character::isDigit).count() >= 7, "Enter a valid contact number.");
        if (id != null && !r.getReservationDate().equals(input.reservationDate()) &&
            food.existsByTableReservationIdAndStatusNot(id, CANCELLED))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancel or unlink the associated food reservation before changing the date.");
        RestaurantTable table = tables.lockById(input.tableId()).orElseThrow(() -> missing("Table not found."));
        require(input.partySize() <= table.getCapacity(), "Party size exceeds this table's capacity.");
        if (bookings.existsByRestaurantTableIdAndReservationDateAndReservationTimeAndStatusNotAndIdNot(
            table.getId(), input.reservationDate(), input.reservationTime(), CANCELLED, id == null ? 0L : id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This table is already reserved for that date and time.");
        r.setRestaurantTable(table); r.setReservationDate(input.reservationDate()); r.setReservationTime(input.reservationTime());
        r.setPartySize(input.partySize()); r.setContactNumber(contact); r.setStatus(CONFIRMED);
        return tableView(bookings.save(r));
    }
    public TableView cancelTable(Long uid, Long id) {
        User u = user(uid);
        TableReservation r = bookings.lockById(id).orElseThrow(() -> missing("Table reservation not found."));
        authorize(u, r.getUser());
        if (food.existsByTableReservationIdAndStatusNot(id, CANCELLED))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancel or unlink the associated food reservation first.");
        r.setStatus(CANCELLED);
        return tableView(r);
    }
    private FoodView foodView(FoodReservation r) {
        List<FoodLineView> lines = items.findByFoodReservationIdOrderByIdAsc(r.getId()).stream()
            .map(i -> new FoodLineView(i.getMenuItem().getId(), i.getMenuItem().getName(), i.getMenuItem().getPrice(), i.getQuantity())).toList();
        BigDecimal total = lines.stream().map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new FoodView(r.getId(), r.getUser().getId(), r.getUser().getFullName(), r.getTableReservation() == null ? null : r.getTableReservation().getId(),
            r.getReservationDate(), r.getStatus(), lines, total);
    }
    public List<FoodView> foodReservations(Long uid) {
        User u = user(uid);
        return (admin(u) ? food.findAllByOrderByReservationDateDescIdDesc() :
            food.findByUserIdOrderByReservationDateDescIdDesc(uid)).stream().map(this::foodView).toList();
    }
    public FoodView saveFood(Long uid, Long id, FoodInput input) {
        User u = user(uid);
        FoodReservation r = id == null ? new FoodReservation() :
            food.lockById(id).orElseThrow(() -> missing("Food reservation not found."));
        if (id == null) {
            if (admin(u)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Use a customer account to create reservations.");
            r.setUser(u);
        }
        else { authorize(u, r.getUser()); require(!CANCELLED.equals(r.getStatus()), "Cancelled reservations cannot be edited."); }
        require(input.reservationDate() != null && !input.reservationDate().isBefore(today()), "Choose today or a future date.");
        TableReservation linked = null;
        if (input.tableReservationId() != null) {
            linked = bookings.lockById(input.tableReservationId()).orElseThrow(() -> missing("Linked table reservation not found."));
            require(linked.getUser().getId().equals(r.getUser().getId()), "Link only a table reservation belonging to the same customer.");
            require(!CANCELLED.equals(linked.getStatus()) && linked.getReservationDate().equals(input.reservationDate()),
                "Linked table must be active and on the same reservation date.");
        }
        require(input.items() != null && !input.items().isEmpty(), "Select at least one food item.");
        Map<Long, Integer> desired = new TreeMap<>();
        for (FoodLine line : input.items()) {
            require(line != null && line.menuItemId() != null && line.quantity() != null &&
                line.quantity() > 0 && line.quantity() <= 999, "Each quantity must be 1–999.");
            require(desired.putIfAbsent(line.menuItemId(), line.quantity()) == null, "Select each menu item only once.");
        }
        List<FoodReservationItem> old = id == null ? List.of() : items.findByFoodReservationIdOrderByIdAsc(id);
        Map<Long,Integer> previous = new HashMap<>();
        for (FoodReservationItem line : old) previous.put(line.getMenuItem().getId(), line.getQuantity());
        Set<Long> affected = new TreeSet<>(desired.keySet()); affected.addAll(previous.keySet());
        Map<Long,MenuItem> locked = new HashMap<>();
        for (Long key : affected) {
            MenuItem item = menu.lockById(key).orElseThrow(() -> missing("Menu item not found."));
            entityManager.refresh(item, LockModeType.PESSIMISTIC_WRITE);
            int delta = desired.getOrDefault(key, 0) - previous.getOrDefault(key, 0);
            require(delta <= item.getAvailablePortions(), "Not enough portions of " + item.getName() + ".");
            item.setAvailablePortions(item.getAvailablePortions() - (delta));
            locked.put(key, item);
        }
        r.setTableReservation(linked); r.setReservationDate(input.reservationDate()); r.setStatus(CONFIRMED);
        r = food.save(r);
        items.deleteAll(old);
        for (Map.Entry<Long,Integer> entry : desired.entrySet()) {
            FoodReservationItem line = new FoodReservationItem();
            line.setFoodReservation(r); line.setMenuItem(locked.get(entry.getKey())); line.setQuantity(entry.getValue());
            items.save(line);
        }
        return foodView(r);
    }
    public FoodView cancelFood(Long uid, Long id) {
        User u = user(uid);
        FoodReservation r = food.lockById(id).orElseThrow(() -> missing("Food reservation not found."));
        authorize(u, r.getUser());
        if (!CANCELLED.equals(r.getStatus())) {
            Map<Long,Integer> previous = new TreeMap<>();
            for (FoodReservationItem line : items.findByFoodReservationIdOrderByIdAsc(id))
                previous.merge(line.getMenuItem().getId(), line.getQuantity(), Integer::sum);
            for (Map.Entry<Long,Integer> entry : previous.entrySet()) {
                MenuItem item = menu.lockById(entry.getKey()).orElseThrow();
                entityManager.refresh(item, LockModeType.PESSIMISTIC_WRITE);
                item.setAvailablePortions(item.getAvailablePortions() + (entry.getValue()));
            }
            r.setStatus(CANCELLED);
        }
        return foodView(r);
    }
    public RestaurantTable saveCatalogTable(Long uid, Long id, TableCatalogInput input) {
        requireAdmin(uid);
        require(input.tableNumber() != null && input.tableNumber() > 0 && input.capacity() != null && input.capacity() > 0,
            "Table number and capacity must be positive.");
        RestaurantTable t = id == null ? new RestaurantTable() : tables.lockById(id).orElseThrow(() -> missing("Table not found."));
        t.setTableNumber(input.tableNumber()); t.setCapacity(input.capacity());
        return tables.save(t);
    }
    public MenuItem saveCatalogMenu(Long uid, Long id, MenuCatalogInput input) {
        requireAdmin(uid);
        require(!clean(input.name()).isEmpty() && clean(input.name()).length() <= 100 &&
            !clean(input.category()).isEmpty() && clean(input.category()).length() <= 50, "Enter a valid name and category.");
        require(input.price() != null && input.price().signum() >= 0 && input.price().scale() <= 2 &&
            input.price().compareTo(new BigDecimal("99999999.99")) <= 0, "Enter a valid price.");
        require(input.availablePortions() != null && input.availablePortions() >= 0, "Portions cannot be negative.");
        MenuItem item = id == null ? new MenuItem() : menu.lockById(id).orElseThrow(() -> missing("Menu item not found."));
        item.setName(clean(input.name())); item.setCategory(clean(input.category())); item.setPrice(input.price());
        item.setAvailablePortions(input.availablePortions());
        return menu.save(item);
    }
}
