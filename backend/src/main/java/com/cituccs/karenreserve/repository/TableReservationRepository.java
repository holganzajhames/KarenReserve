package com.cituccs.karenreserve.repository;

import com.cituccs.karenreserve.entity.TableReservation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.*;

public interface TableReservationRepository extends JpaRepository<TableReservation, Long> {
    List<TableReservation> findByUserIdOrderByReservationDateDescIdDesc(Long userId);
    List<TableReservation> findAllByOrderByReservationDateDescIdDesc();
    boolean existsByRestaurantTableIdAndReservationDateAndReservationTimeAndStatusNotAndIdNot(Long tableId, LocalDate date, LocalTime time, String status, Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from TableReservation r where r.id = :id")
    Optional<TableReservation> lockById(@Param("id") Long id);
}
