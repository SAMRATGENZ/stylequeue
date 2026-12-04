package com.stylequeue.stylequeue.controller;

import com.stylequeue.stylequeue.entity.*;
import com.stylequeue.stylequeue.repository.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final SalonServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final ReviewRepository reviewRepository;

    public ApiController(SalonServiceRepository serviceRepository,
                         UserRepository userRepository,
                         TimeSlotRepository timeSlotRepository,
                         ReviewRepository reviewRepository) {
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.reviewRepository = reviewRepository;
    }

    public static class StylistInfo {
        public Long id;
        public String name;
        public String email;
    }

    public static class SlotInfo {
        public Long id;
        public String date;
        public String startTime;
        public String endTime;
        public String status;
    }

    public static class ReviewInfo {
        public String customerName;
        public String serviceName;
        public int rating;
        public String comment;
    }

    @GetMapping("/services")
    public List<SalonService> getServices() {
        return serviceRepository.findAll();
    }

    @GetMapping("/stylists")
    public List<StylistInfo> getStylists() {
        List<StylistInfo> list = new ArrayList<>();
        for (User u : userRepository.findByRole(Role.STYLIST)) {
            StylistInfo info = new StylistInfo();
            info.id = u.getId();
            info.name = u.getName();
            info.email = u.getEmail();
            list.add(info);
        }
        return list;
    }

    @GetMapping("/slots")
    public List<SlotInfo> getAvailableSlots(@RequestParam Long stylistId,
                                            @RequestParam(required = false) String date) {
        LocalDate targetDate = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : LocalDate.now();
        List<TimeSlot> slots = timeSlotRepository.findByStylistIdAndSlotDateAndStatusOrderByStartTimeAsc(
                stylistId, targetDate, TimeSlot.Status.AVAILABLE);
        List<SlotInfo> list = new ArrayList<>();
        for (TimeSlot s : slots) {
            SlotInfo info = new SlotInfo();
            info.id = s.getId();
            info.date = s.getSlotDate().toString();
            info.startTime = s.getStartTime().toString();
            info.endTime = s.getEndTime().toString();
            info.status = s.getStatus().name();
            list.add(info);
        }
        return list;
    }

    @GetMapping("/reviews")
    public List<ReviewInfo> getReviews() {
        List<ReviewInfo> list = new ArrayList<>();
        for (Review r : reviewRepository.findTop6ByOrderByCreatedAtDesc()) {
            ReviewInfo info = new ReviewInfo();
            info.customerName = r.getCustomer().getName();
            info.serviceName = r.getAppointment().getService().getName();
            info.rating = r.getRating();
            info.comment = r.getComment();
            list.add(info);
        }
        return list;
    }
}
