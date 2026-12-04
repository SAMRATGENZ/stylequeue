package com.stylequeue.stylequeue.controller;

import com.stylequeue.stylequeue.entity.Appointment;
import com.stylequeue.stylequeue.entity.Role;
import com.stylequeue.stylequeue.entity.SalonService;
import com.stylequeue.stylequeue.entity.User;
import com.stylequeue.stylequeue.repository.AppointmentRepository;
import com.stylequeue.stylequeue.repository.SalonServiceRepository;
import com.stylequeue.stylequeue.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final SalonServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(SalonServiceRepository serviceRepository,
                           UserRepository userRepository,
                           AppointmentRepository appointmentRepository,
                           PasswordEncoder passwordEncoder) {
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Appointment> todayList = appointmentRepository.findByBookingDateOrderByTokenNumberAsc(LocalDate.now());
        double todayRevenue = todayList.stream()
                .filter(a -> a.getStatus() == Appointment.Status.COMPLETED)
                .mapToDouble(a -> a.getService().getPrice())
                .sum();

        model.addAttribute("services", serviceRepository.findAll());
        model.addAttribute("stylists", userRepository.findByRole(Role.STYLIST));
        model.addAttribute("todayAppointments", todayList);
        model.addAttribute("todayRevenue", todayRevenue);
        return "admin-dashboard";
    }

    @PostMapping("/services")
    public String addService(@RequestParam String name,
                             @RequestParam String description,
                             @RequestParam int durationMinutes,
                             @RequestParam double price,
                             RedirectAttributes redirectAttributes) {
        SalonService s = new SalonService();
        s.setName(name);
        s.setDescription(description);
        s.setDurationMinutes(durationMinutes);
        s.setPrice(price);
        serviceRepository.save(s);
        redirectAttributes.addFlashAttribute("success", "Service added: " + name);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/stylists")
    public String addStylist(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String phone,
                             @RequestParam String password,
                             RedirectAttributes redirectAttributes) {
        if (userRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Email already exists!");
            return "redirect:/admin/dashboard";
        }
        User stylist = new User();
        stylist.setName(name);
        stylist.setEmail(email);
        stylist.setPhone(phone);
        stylist.setPassword(passwordEncoder.encode(password));
        stylist.setRole(Role.STYLIST);
        userRepository.save(stylist);
        redirectAttributes.addFlashAttribute("success", "Stylist added: " + name);
        return "redirect:/admin/dashboard";
    }
}
