package com.cituccs.karenreserve.repository;

import com.cituccs.karenreserve.entity.FoodReservation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.*;

public interface FoodReservationRepository extends JpaRepository<FoodReservation, Long> {
    List<FoodReservation> findByUserIdOrderByReservationDateDescIdDesc(Long userId);
    List<FoodReservation> findAllByOrderByReservationDateDescIdDesc();
    boolean existsByTableReservationIdAndStatusNot(Long tableReservationId, String status);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from FoodReservation r where r.id = :id")
    Optional<FoodReservation> lockById(@Param("id") Long id);
}
