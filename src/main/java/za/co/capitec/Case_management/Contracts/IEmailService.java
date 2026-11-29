package za.co.capitec.Case_management.Contracts;

public interface IEmailService {
    void sendBookingReceived(String to, String customerName,
                             String reference);

    void sendAppointmentConfirmed(String to, String customerName,
                                  String reference);

    void sendAppointmentCancelled(String to, String customerName,
                                  String reference);

    void sendAppointmentCompleted(String to, String customerName,
                                  String reference);
    void  rescheduleAppointmentConfirmed(String to, String customerName,
                                         String reference);
}
