package com.stylequeue.stylequeue.controller;

import com.stylequeue.stylequeue.entity.*;
import com.stylequeue.stylequeue.repository.*;
import com.stylequeue.stylequeue.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final UserRepository userRepository;
    private final SalonServiceRepository serviceRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final AppointmentRepository appointmentRepository;
    private final ReviewRepository reviewRepository;
    private final BookingService bookingService;

    public CustomerController(UserRepository userRepository,
                              SalonServiceRepository serviceRepository,
                              TimeSlotRepository timeSlotRepository,
                              AppointmentRepository appointmentRepository,
                              ReviewRepository reviewRepository,
                              BookingService bookingService) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.appointmentRepository = appointmentRepository;
        this.reviewRepository = reviewRepository;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) Long stylistId,
                            @RequestParam(required = false) String date,
                            Principal principal,
                            Model model) {
        User customer = userRepository.findByEmail(principal.getName()).orElseThrow();
        List<User> stylists = userRepository.findByRole(Role.STYLIST);
        LocalDate selectedDate = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : LocalDate.now();
        Long activeStylistId = (stylistId != null) ? stylistId : (!stylists.isEmpty() ? stylists.get(0).getId() : null);

        List<TimeSlot> availableSlots = (activeStylistId != null)
                ? timeSlotRepository.findByStylistIdAndSlotDateAndStatusOrderByStartTimeAsc(
                activeStylistId, selectedDate, TimeSlot.Status.AVAILABLE)
                : List.of();

        List<Appointment> myAppointments = appointmentRepository.findByCustomerIdOrderByBookingDateDesc(customer.getId());
        Map<Long, Integer> waitTimes = new HashMap<>();
        Set<Long> reviewedIds = new HashSet<>();
        for (Appointment a : myAppointments) {
            waitTimes.put(a.getId(), bookingService.getEstimatedWaitMinutes(a));
            if (reviewRepository.existsByAppointmentId(a.getId())) {
                reviewedIds.add(a.getId());
            }
        }

        model.addAttribute("customer", customer);
        model.addAttribute("services", serviceRepository.findAll());
        model.addAttribute("stylists", stylists);
        model.addAttribute("selectedStylistId", activeStylistId);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("availableSlots", availableSlots);
        model.addAttribute("myAppointments", myAppointments);
        model.addAttribute("waitTimes", waitTimes);
        model.addAttribute("reviewedIds", reviewedIds);
        return "customer-dashboard";
    }

    @PostMapping("/book")
    public String book(@RequestParam Long slotId,
                       @RequestParam Long serviceId,
                       Principal principal,
                       RedirectAttributes redirectAttributes) {
        try {
            User customer = userRepository.findByEmail(principal.getName()).orElseThrow();
            Appointment booked = bookingService.bookAppointment(customer, slotId, serviceId);
            redirectAttributes.addFlashAttribute("success",
                    "Booked! Your Token Number is T-" + String.format("%02d", booked.getTokenNumber()));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/dashboard";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        try {
            User customer = userRepository.findByEmail(principal.getName()).orElseThrow();
            bookingService.cancelAppointment(id, customer);
            redirectAttributes.addFlashAttribute("success", "Appointment cancelled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/dashboard";
    }

    @PostMapping("/review")
    public String submitReview(@RequestParam Long appointmentId,
                               @RequestParam int rating,
                               @RequestParam String comment,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        User customer = userRepository.findByEmail(principal.getName()).orElseThrow();
        Appointment appt = appointmentRepository.findById(appointmentId).orElseThrow();
        if (appt.getCustomer().getId().equals(customer.getId())
                && appt.getStatus() == Appointment.Status.COMPLETED
                && !reviewRepository.existsByAppointmentId(appointmentId)) {
            Review r = new Review();
            r.setAppointment(appt);
            r.setCustomer(customer);
            r.setRating(Math.max(1, Math.min(5, rating)));
            r.setComment(comment);
            reviewRepository.save(r);
            redirectAttributes.addFlashAttribute("success", "Thank you for your review!");
        }
        return "redirect:/customer/dashboard";
    }
}