package com.cituccs.karenreserve.repository;

import com.cituccs.karenreserve.entity.FoodReservationItem;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.*;

public interface FoodReservationItemRepository extends JpaRepository<FoodReservationItem, Long> {
    List<FoodReservationItem> findByFoodReservationIdOrderByIdAsc(Long foodReservationId);
    void deleteByFoodReservationId(Long foodReservationId);
}
