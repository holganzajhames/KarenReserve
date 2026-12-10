package com.cituccs.karenreserve.config;

import com.cituccs.karenreserve.entity.MenuItem;
import com.cituccs.karenreserve.entity.RestaurantTable;
import com.cituccs.karenreserve.repository.MenuItemRepository;
import com.cituccs.karenreserve.repository.RestaurantTableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Adds the initial restaurant catalog after Hibernate has created the tables.
 * Existing catalog records, stock, and reservations are never reset.
 */
@Component
@ConditionalOnProperty(name="app.seed-demo-data", havingValue="true", matchIfMissing=true)
public class DemoData implements CommandLineRunner {
    private final RestaurantTableRepository tables;
    private final MenuItemRepository menu;

    public DemoData(RestaurantTableRepository tables, MenuItemRepository menu) {
        this.tables = tables;
        this.menu = menu;
    }

    @Override
    public void run(String... args) {
        if (tables.count() == 0) {
            tables.saveAll(List.of(table(1,2), table(2,2), table(3,4),
                table(4,4), table(5,6), table(6,8)));
        }
        if (menu.count() == 0) {
            menu.saveAll(List.of(
                food("Chicken Inasal","Mains","189.00",20),
                food("Pork Sisig","Mains","249.00",18),
                food("Grilled Bangus","Mains","229.00",12),
                food("Garlic Rice","Sides","45.00",40),
                food("Lumpiang Shanghai","Sides","129.00",20),
                food("Mango Float","Desserts","99.00",15),
                food("Iced Tea","Drinks","65.00",30),
                food("Calamansi Juice","Drinks","75.00",25)
            ));
        }
    }

    private RestaurantTable table(int number, int capacity) {
        RestaurantTable t = new RestaurantTable();
        t.setTableNumber(number);
        t.setCapacity(capacity);
        return t;
    }

    private MenuItem food(String name, String category, String price, int portions) {
        MenuItem item = new MenuItem();
        item.setName(name);
        item.setCategory(category);
        item.setPrice(new BigDecimal(price));
        item.setAvailablePortions(portions);
        return item;
    }
}
