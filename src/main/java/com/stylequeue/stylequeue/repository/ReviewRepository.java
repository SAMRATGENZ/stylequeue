package com.stylequeue.stylequeue.repository;

import com.stylequeue.stylequeue.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findTop6ByOrderByCreatedAtDesc();
    boolean existsByAppointmentId(Long appointmentId);
}
