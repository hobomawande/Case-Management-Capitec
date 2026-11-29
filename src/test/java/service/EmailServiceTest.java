package service;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import za.co.capitec.Case_management.Services.EmailService;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailService emailService;

    private final String fromEmail = "noreply@capitec.co.za";
    private final String customerEmail = "customer@test.com";
    private final String customerName = "John Doe";
    private final String reference = "APT-12345678";

    @BeforeEach
    void setUp() throws Exception {

        emailService = new EmailService(mailSender);

        // Inject @Value field manually
        Field field = EmailService.class.getDeclaredField("fromEmail");
        field.setAccessible(true);
        field.set(emailService, fromEmail);
    }


    @Test
    void sendBookingReceived_ShouldSendCorrectEmail() {

        emailService.sendBookingReceived(
                customerEmail,
                customerName,
                reference
        );

        SimpleMailMessage message = captureEmail();

        assertEquals(fromEmail, message.getFrom());
        assertEquals(customerEmail, message.getTo()[0]);

        assertEquals(
                "Appointment Booking Received",
                message.getSubject()
        );

        assertTrue(message.getText().contains("Dear John Doe"));
        assertTrue(message.getText().contains("booking has been received"));
        assertTrue(message.getText().contains(reference));
        assertTrue(message.getText().contains("awaiting confirmation"));

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }


    @Test
    void sendAppointmentConfirmed_ShouldSendCorrectEmail() {

        emailService.sendAppointmentConfirmed(
                customerEmail,
                customerName,
                reference
        );

        SimpleMailMessage message = captureEmail();

        assertEquals(fromEmail, message.getFrom());
        assertEquals(customerEmail, message.getTo()[0]);

        assertEquals(
                "Appointment Confirmed",
                message.getSubject()
        );

        assertTrue(message.getText().contains("Dear John Doe"));
        assertTrue(message.getText().contains("has been confirmed"));
        assertTrue(message.getText().contains(reference));
        assertTrue(message.getText().contains("look forward to seeing you"));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void rescheduleAppointmentConfirmed_ShouldSendCorrectEmail() {

        emailService.rescheduleAppointmentConfirmed(
                customerEmail,
                customerName,
                reference
        );

        SimpleMailMessage message = captureEmail();

        assertEquals(fromEmail, message.getFrom());
        assertEquals(customerEmail, message.getTo()[0]);

        assertEquals(
                "Appointment reschedule Confirmed",
                message.getSubject()
        );

        assertTrue(message.getText().contains("Dear John Doe"));
        assertTrue(message.getText().contains("Appointment has been reschedule"));
        assertTrue(message.getText().contains(reference));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendAppointmentCancelled_ShouldSendCorrectEmail() {

        emailService.sendAppointmentCancelled(
                customerEmail,
                customerName,
                reference
        );

        SimpleMailMessage message = captureEmail();

        assertEquals(fromEmail, message.getFrom());
        assertEquals(customerEmail, message.getTo()[0]);

        assertEquals(
                "Appointment Cancelled",
                message.getSubject()
        );

        assertTrue(message.getText().contains("Dear John Doe"));
        assertTrue(message.getText().contains("has been cancelled"));
        assertTrue(message.getText().contains(reference));
        assertTrue(message.getText().contains("contact us"));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendAppointmentCompleted_ShouldSendCorrectEmail() {

        emailService.sendAppointmentCompleted(
                customerEmail,
                customerName,
                reference
        );

        SimpleMailMessage message = captureEmail();

        assertEquals(fromEmail, message.getFrom());
        assertEquals(customerEmail, message.getTo()[0]);

        assertEquals(
                "Appointment Completed",
                message.getSubject()
        );

        assertTrue(message.getText().contains("Dear John Doe"));
        assertTrue(message.getText().contains("successfully completed"));
        assertTrue(message.getText().contains(reference));
        assertTrue(message.getText().contains("Thank you for choosing Capitec"));

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendBookingReceived_ShouldSendEmailOnlyOnce() {

        emailService.sendBookingReceived(
                customerEmail,
                customerName,
                reference
        );

        verify(mailSender, times(1))
                .send(any(SimpleMailMessage.class));
    }

    private SimpleMailMessage captureEmail() {

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        return captor.getValue();
    }
}

