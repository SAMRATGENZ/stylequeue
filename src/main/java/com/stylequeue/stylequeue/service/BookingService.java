package com.stylequeue.stylequeue.service;

import com.stylequeue.stylequeue.entity.*;
import com.stylequeue.stylequeue.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class BookingService {

    private final TimeSlotRepository timeSlotRepository;
    private final AppointmentRepository appointmentRepository;
    private final SalonServiceRepository serviceRepository;
    private final EmailService emailService;

    public BookingService(TimeSlotRepository timeSlotRepository,
                          AppointmentRepository appointmentRepository,
                          SalonServiceRepository serviceRepository,
                          EmailService emailService) {
        this.timeSlotRepository = timeSlotRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.emailService = emailService;
    }

    @Transactional
    public void generateSlots(User stylist, LocalDate date, LocalTime start, LocalTime end, int intervalMinutes) {
        LocalTime current = start;
        while (!current.plusMinutes(intervalMinutes).isAfter(end)) {
            TimeSlot slot = new TimeSlot();
            slot.setStylist(stylist);
            slot.setSlotDate(date);
            slot.setStartTime(current);
            slot.setEndTime(current.plusMinutes(intervalMinutes));
            slot.setStatus(TimeSlot.Status.AVAILABLE);
            timeSlotRepository.save(slot);
            current = current.plusMinutes(intervalMinutes);
        }
    }

    @Transactional
    public Appointment bookAppointment(User customer, Long slotId, Long serviceId) {
        TimeSlot slot = timeSlotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Time slot not found"));

        if (slot.getStatus() != TimeSlot.Status.AVAILABLE) {
            throw new IllegalStateException("Sorry! This slot was just booked by someone else.");
        }

        SalonService salonService = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Service not found"));

        slot.setStatus(TimeSlot.Status.BOOKED);
        timeSlotRepository.save(slot);

        int nextToken = appointmentRepository.findMaxTokenNumberByDate(slot.getSlotDate()) + 1;

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setStylist(slot.getStylist());
        appointment.setService(salonService);
        appointment.setTimeSlot(slot);
        appointment.setBookingDate(slot.getSlotDate());
        appointment.setTokenNumber(nextToken);
        appointment.setStatus(Appointment.Status.BOOKED);

        Appointment saved = appointmentRepository.save(appointment);
        emailService.sendBookingConfirmation(saved);
        return saved;
    }

    @Transactional
    public void cancelAppointment(Long appointmentId, User customer) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        if (!appointment.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("You can only cancel your own appointment.");
        }

        if (appointment.getStatus() != Appointment.Status.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be cancelled.");
        }

        LocalDateTime slotStart = LocalDateTime.of(
                appointment.getTimeSlot().getSlotDate(),
                appointment.getTimeSlot().getStartTime());

        if (LocalDateTime.now().isAfter(slotStart.minusHours(2))) {
            throw new IllegalStateException("Cannot cancel within 2 hours of the appointment.");
        }

        appointment.setStatus(Appointment.Status.CANCELLED);
        appointment.getTimeSlot().setStatus(TimeSlot.Status.AVAILABLE);
        timeSlotRepository.save(appointment.getTimeSlot());
        appointmentRepository.save(appointment);
    }

    @Transactional
    public void updateStatus(Long appointmentId, User stylist, Appointment.Status newStatus) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        if (!appointment.getStylist().getId().equals(stylist.getId())) {
            throw new SecurityException("Not authorized for this appointment.");
        }

        appointment.setStatus(newStatus);
        if (newStatus == Appointment.Status.CANCELLED) {
            appointment.getTimeSlot().setStatus(TimeSlot.Status.AVAILABLE);
            timeSlotRepository.save(appointment.getTimeSlot());
        }
        appointmentRepository.save(appointment);
    }

    public int getEstimatedWaitMinutes(Appointment target) {
        if (target.getStatus() != Appointment.Status.BOOKED) {
            return 0;
        }
        List<Appointment> todayQueue = appointmentRepository
                .findByStylistIdAndBookingDateOrderByTokenNumberAsc(
                        target.getStylist().getId(), target.getBookingDate());

        int waitMinutes = 0;
        for (Appointment a : todayQueue) {
            if (a.getTokenNumber() < target.getTokenNumber()
                    && (a.getStatus() == Appointment.Status.BOOKED || a.getStatus() == Appointment.Status.IN_PROGRESS)) {
                waitMinutes += a.getService().getDurationMinutes();
            }
        }
        return waitMinutes;
    }
}