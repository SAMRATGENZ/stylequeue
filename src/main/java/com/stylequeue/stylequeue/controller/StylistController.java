package com.stylequeue.stylequeue.controller;

import com.stylequeue.stylequeue.entity.Appointment;
import com.stylequeue.stylequeue.entity.User;
import com.stylequeue.stylequeue.repository.AppointmentRepository;
import com.stylequeue.stylequeue.repository.TimeSlotRepository;
import com.stylequeue.stylequeue.repository.UserRepository;
import com.stylequeue.stylequeue.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/stylist")
public class StylistController {

    private final UserRepository userRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final AppointmentRepository appointmentRepository;
    private final BookingService bookingService;

    public StylistController(UserRepository userRepository,
                             TimeSlotRepository timeSlotRepository,
                             AppointmentRepository appointmentRepository,
                             BookingService bookingService) {
        this.userRepository = userRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.appointmentRepository = appointmentRepository;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String date,
                            Principal principal,
                            Model model) {
        User stylist = userRepository.findByEmail(principal.getName()).orElseThrow();
        LocalDate selectedDate = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : LocalDate.now();

        model.addAttribute("stylist", stylist);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("slots", timeSlotRepository.findByStylistIdAndSlotDateOrderByStartTimeAsc(stylist.getId(), selectedDate));
        model.addAttribute("appointments", appointmentRepository.findByStylistIdAndBookingDateOrderByTokenNumberAsc(stylist.getId(), selectedDate));
        return "stylist-dashboard";
    }

    @PostMapping("/slots")
    public String createSlots(@RequestParam String date,
                              @RequestParam String startTime,
                              @RequestParam String endTime,
                              @RequestParam(defaultValue = "30") int interval,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        User stylist = userRepository.findByEmail(principal.getName()).orElseThrow();
        bookingService.generateSlots(
                stylist,
                LocalDate.parse(date),
                LocalTime.parse(startTime),
                LocalTime.parse(endTime),
                interval
        );
        redirectAttributes.addFlashAttribute("success", "Time slots generated for " + date);
        return "redirect:/stylist/dashboard?date=" + date;
    }

    @PostMapping("/appointment/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam Appointment.Status status,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        User stylist = userRepository.findByEmail(principal.getName()).orElseThrow();
        bookingService.updateStatus(id, stylist, status);
        redirectAttributes.addFlashAttribute("success", "Status updated to " + status);
        return "redirect:/stylist/dashboard";
    }
}
