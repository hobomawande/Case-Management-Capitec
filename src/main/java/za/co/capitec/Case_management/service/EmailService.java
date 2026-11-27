package za.co.capitec.Case_management.service;

import za.co.capitec.Case_management.contract.IEmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService implements IEmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    private void sendEmail(String to, String subject, String body) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    @Override
    public void sendBookingReceived(
            String to, String customerName, String reference) {

        sendEmail(
                to,
                "Appointment Booking Received",
                "Dear " + customerName + ",\n\n" +
                        "Your appointment booking has been received.\n" +
                        "Reference: " + reference + "\n\n" +
                        "Your appointment is awaiting confirmation.\n\n" +
                        "Thank you for choosing Capitec."
        );
    }

    @Override
    public void sendAppointmentConfirmed(
            String to, String customerName, String reference) {

        sendEmail(
                to,
                "Appointment Confirmed",
                "Dear " + customerName + ",\n\n" +
                        "Your appointment has been confirmed.\n" +
                        "Reference: " + reference + "\n\n" +
                        "We look forward to seeing you.\n\n" +
                        "Capitec"
        );
    }

    @Override
    public void rescheduleAppointmentConfirmed(
            String to, String customerName, String reference) {

        sendEmail(
                to,
                "Appointment reschedule Confirmed",
                "Dear " + customerName + ",\n\n" +
                        "Your appointment has been reschedule.\n" +
                        "Reference: " + reference + "\n\n" +
                        "We look forward to seeing you.\n\n" +
                        "Capitec"
        );
    }

    @Override
    public void sendAppointmentCancelled(
            String to, String customerName, String reference) {

        sendEmail(
                to,
                "Appointment Cancelled",
                "Dear " + customerName + ",\n\n" +
                        "Your appointment has been cancelled.\n" +
                        "Reference: " + reference + "\n\n" +
                        "Please contact us if you need assistance.\n\n" +
                        "Capitec"
        );
    }

    @Override
    public void sendAppointmentCompleted(
            String to, String customerName, String reference) {

        sendEmail(
                to,
                "Appointment Completed",
                "Dear " + customerName + ",\n\n" +
                        "Your appointment has been successfully completed.\n" +
                        "Reference: " + reference + "\n\n" +
                        "Thank you for choosing Capitec."
        );
    }
}
