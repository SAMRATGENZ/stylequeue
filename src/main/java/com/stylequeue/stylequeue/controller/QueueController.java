package com.stylequeue.stylequeue.controller;

import com.stylequeue.stylequeue.entity.Appointment;
import com.stylequeue.stylequeue.repository.AppointmentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
public class QueueController {

    private final AppointmentRepository appointmentRepository;

    public QueueController(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public static class QueueItem {
        public String token;
        public String stylist;
        public String service;
        public String status;
        public String time;
    }

    @GetMapping("/queue/live")
    public String liveQueuePage(Model model) {
        List<Appointment> today = appointmentRepository.findByBookingDateOrderByTokenNumberAsc(LocalDate.now());
        model.addAttribute("appointments", today);
        return "live-queue";
    }

    @GetMapping("/api/queue/live")
    @ResponseBody
    public List<QueueItem> liveQueueApi() {
        List<Appointment> today = appointmentRepository.findByBookingDateOrderByTokenNumberAsc(LocalDate.now());
        List<QueueItem> result = new ArrayList<>();
        for (Appointment a : today) {
            if (a.getStatus() == Appointment.Status.BOOKED || a.getStatus() == Appointment.Status.IN_PROGRESS) {
                QueueItem item = new QueueItem();
                item.token = "T-" + String.format("%02d", a.getTokenNumber());
                item.stylist = a.getStylist().getName();
                item.service = a.getService().getName();
                item.status = a.getStatus().name();
                item.time = a.getTimeSlot().getStartTime().toString();
                result.add(item);
            }
        }
        return result;
    }
}