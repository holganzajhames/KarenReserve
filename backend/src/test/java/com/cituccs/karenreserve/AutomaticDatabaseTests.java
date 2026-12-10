package com.cituccs.karenreserve;

import com.cituccs.karenreserve.config.DemoData;
import com.cituccs.karenreserve.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:automaticsetup;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=update",
    "app.seed-demo-data=true"
})
class AutomaticDatabaseTests {
    @Autowired RestaurantTableRepository tables;
    @Autowired MenuItemRepository menu;
    @Autowired UserRepository users;
    @Autowired TableReservationRepository tableReservations;
    @Autowired FoodReservationRepository foodReservations;
    @Autowired FoodReservationItemRepository items;
    @Autowired DemoData demoData;

    @Test
    void createsSixEntityTablesAndSeedsCatalogOnce() {
        assertEquals(6, tables.count());
        assertEquals(8, menu.count());
        assertEquals(0, users.count());
        assertEquals(0, tableReservations.count());
        assertEquals(0, foodReservations.count());
        assertEquals(0, items.count());
        var item = menu.findAllByOrderByCategoryAscNameAsc().get(0);
        item.setAvailablePortions(7);
        menu.save(item);
        demoData.run();
        assertEquals(6, tables.count());
        assertEquals(8, menu.count());
        assertEquals(7, menu.findById(item.getId()).orElseThrow().getAvailablePortions());
    }
}
