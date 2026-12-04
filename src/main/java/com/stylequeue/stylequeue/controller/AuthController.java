package com.stylequeue.stylequeue.controller;

import com.stylequeue.stylequeue.entity.Role;
import com.stylequeue.stylequeue.entity.User;
import com.stylequeue.stylequeue.repository.ReviewRepository;
import com.stylequeue.stylequeue.repository.SalonServiceRepository;
import com.stylequeue.stylequeue.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final SalonServiceRepository serviceRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          SalonServiceRepository serviceRepository,
                          ReviewRepository reviewRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("services", serviceRepository.findAll());
        model.addAttribute("stylists", userRepository.findByRole(Role.STYLIST));
        model.addAttribute("reviews", reviewRepository.findTop6ByOrderByCreatedAtDesc());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerCustomer(@RequestParam String name,
                                   @RequestParam String email,
                                   @RequestParam String phone,
                                   @RequestParam String password,
                                   @RequestParam(defaultValue = "CUSTOMER") String role,
                                   @RequestParam(required = false) String inviteCode,
                                   RedirectAttributes redirectAttributes) {
        if (userRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Email is already registered!");
            return "redirect:/register";
        }
        boolean isStylist = role.equalsIgnoreCase("STYLIST");
        if (isStylist && !"STYLE2026".equals(inviteCode)) {
            redirectAttributes.addFlashAttribute("error", "Invalid Studio Invite Code! Only authorized stylists can register.");
            return "redirect:/register?type=stylist";
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(isStylist ? Role.STYLIST : Role.CUSTOMER);
        userRepository.save(user);

        redirectAttributes.addFlashAttribute("success",
                (isStylist ? "Stylist" : "Customer") + " account created! Please login.");
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String redirectDashboard(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority();
        if (role.equals("ROLE_ADMIN")) return "redirect:/admin/dashboard";
        if (role.equals("ROLE_STYLIST")) return "redirect:/stylist/dashboard";
        return "redirect:/customer/dashboard";
    }
}