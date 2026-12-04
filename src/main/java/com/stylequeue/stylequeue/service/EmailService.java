package com.stylequeue.stylequeue.service;

import com.stylequeue.stylequeue.entity.Appointment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendBookingConfirmation(Appointment appt) {
        if (mailSender == null) return;
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(appt.getCustomer().getEmail());
            msg.setSubject("StyleQueue Booking Confirmed - Token T-" + String.format("%02d", appt.getTokenNumber()));
            msg.setText(
                    "Hi " + appt.getCustomer().getName() + ",\n\n" +
                            "Your salon appointment is confirmed!\n" +
                            "Token: T-" + String.format("%02d", appt.getTokenNumber()) + "\n" +
                            "Service: " + appt.getService().getName() + "\n" +
                            "Stylist: " + appt.getStylist().getName() + "\n" +
                            "Date & Time: " + appt.getBookingDate() + " at " + appt.getTimeSlot().getStartTime() + "\n\n" +
                            "See you at StyleQueue Studio!"
            );
            mailSender.send(msg);
        } catch (Exception e) {
            System.out.println("Email not sent (configure Gmail SMTP in application.properties): " + e.getMessage());
        }
    }
}
