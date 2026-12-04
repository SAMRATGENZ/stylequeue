package com.stylequeue.stylequeue.repository;

import com.stylequeue.stylequeue.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByCustomerIdOrderByBookingDateDesc(Long customerId);

    List<Appointment> findByStylistIdAndBookingDateOrderByTokenNumberAsc(
            Long stylistId, LocalDate bookingDate);

    List<Appointment> findByBookingDateOrderByTokenNumberAsc(LocalDate bookingDate);

    @Query("SELECT COALESCE(MAX(a.tokenNumber), 0) FROM Appointment a WHERE a.bookingDate = :date")
    int findMaxTokenNumberByDate(@Param("date") LocalDate date);
}
