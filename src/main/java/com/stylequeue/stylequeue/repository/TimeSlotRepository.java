package com.stylequeue.stylequeue.repository;

import com.stylequeue.stylequeue.entity.TimeSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TimeSlot t WHERE t.id = :id")
    Optional<TimeSlot> findByIdForUpdate(@Param("id") Long id);

    List<TimeSlot> findByStylistIdAndSlotDateAndStatusOrderByStartTimeAsc(
            Long stylistId, LocalDate slotDate, TimeSlot.Status status);

    List<TimeSlot> findByStylistIdAndSlotDateOrderByStartTimeAsc(
            Long stylistId, LocalDate slotDate);
}
