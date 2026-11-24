package za.co.capitec.Case_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.appointment.Appointment;
import za.co.capitec.Case_management.appointment.AppointmentStatus;
import za.co.capitec.Case_management.branch.Branch;
import za.co.capitec.Case_management.cases.CaseHistory;
import za.co.capitec.Case_management.cases.CasePriority;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.cases.CaseStatus;
import za.co.capitec.Case_management.customer.Customer;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.repository.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;
    private final CaseRepository caseRepository;
    private final CaseHistoryRepository historyRepository;

    @Transactional
    public Appointment bookAppointment(AppointmentRequest request) {

        Customer customer = customerRepository.findById( request.customerId()).orElseThrow(() ->
                new RuntimeException("Customer not found"));

        Branch branch = branchRepository.findById( request.branchId()
        ).orElseThrow(() ->
                new RuntimeException("Branch not found"));

        if (!branch.isActive()) {
            throw new RuntimeException("Branch is inactive");
        }

        if (request.appointmentDate().isBefore(
                LocalDate.now())) {
            throw new RuntimeException(
                    "Appointment date cannot be in the past");
        }

        if (request.appointmentDate().equals(LocalDate.now())
                && !request.startTime().isAfter(LocalTime.now())) {
            throw new RuntimeException(
                    "Appointment time must be in the future");
        }

        boolean occupied =
                appointmentRepository.existsByBranchIdAndAppointmentDateAndStartTimeAndStatusNot(
                        branch.getId(),
                        request.appointmentDate(),
                        request.startTime(),
                        AppointmentStatus.CANCELLED
                );

        if (occupied) {
            throw new RuntimeException(
                    "Appointment slot is already booked");
        }

        Appointment appointment = new Appointment();

        appointment.setCustomer(customer);
        appointment.setBranch(branch);
        appointment.setAppointmentDate(
                request.appointmentDate());
        appointment.setStartTime(request.startTime());
        appointment.setReason(request.reason());
        appointment.setDescription(request.description());
        appointment.setStatus(AppointmentStatus.BOOKED);
        appointment.setBookingReference(
                "APT-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );

        appointment = appointmentRepository.save(appointment);

        CaseRecord caseRecord = new CaseRecord();
        caseRecord.setCaseNumber(
                "CASE-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );
        caseRecord.setCustomer(customer);
        caseRecord.setAppointment(appointment);
        caseRecord.setDescription(request.description());
        caseRecord.setPriority(CasePriority.MEDIUM);
        caseRecord.setStatus(CaseStatus.OPEN);

        caseRecord = caseRepository.save(caseRecord);

        CaseHistory history = new CaseHistory();
        history.setCaseRecord(caseRecord);
        history.setOldStatus(null);
        history.setNewStatus(CaseStatus.OPEN);
        history.setNotes("Case automatically created from appointment");

        historyRepository.save(history);

        return appointment;
    }
}
