package za.co.capitec.Case_management.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.appointment.Appointment;
import za.co.capitec.Case_management.appointment.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByCustomerId(UUID customerId);

    List<Appointment> findByAppointmentDate(
            LocalDate appointmentDate
    );

    List<Appointment> findByBranchIdAndAppointmentDate(
            UUID branchId,
            LocalDate appointmentDate
    );

    boolean existsByBranchIdAndAppointmentDateAndStartTimeAndStatusNot(
            UUID branchId,
            LocalDate appointmentDate,
            LocalTime startTime,
            AppointmentStatus status
    );

    List<Appointment> findByStatus(
            AppointmentStatus status
    );
}