package za.co.capitec.Case_management.service;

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
import za.co.capitec.Case_management.dto.response.AppointmentResponse;
import za.co.capitec.Case_management.repository.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;
    private final CaseRepository caseRepository;
    private final CaseHistoryRepository historyRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, CustomerRepository customerRepository, BranchRepository branchRepository, CaseRepository caseRepository, CaseHistoryRepository historyRepository) {
        this.appointmentRepository = appointmentRepository;
        this.customerRepository = customerRepository;
        this.branchRepository = branchRepository;
        this.caseRepository = caseRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public AppointmentResponse bookAppointment(
            AppointmentRequest request) {

        Customer customer = customerRepository
                .findById(request.customerId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        Branch branch = branchRepository
                .findById(request.branchId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Branch not found"));

        if (!branch.isActive()) {
            throw new IllegalArgumentException(
                    "Branch is not active");
        }

        validateAppointmentTime(
                request.appointmentDate(),
                request.startTime()
        );

        boolean occupied =
                appointmentRepository
                        .existsByBranchIdAndAppointmentDateAndStartTimeAndStatusNot(
                                branch.getId(),
                                request.appointmentDate(),
                                request.startTime(),
                                AppointmentStatus.CANCELLED
                        );

        if (occupied) {
            throw new IllegalStateException(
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

        // Automatically create case
        CaseRecord caseRecord = new CaseRecord();

        caseRecord.setCaseNumber(
                "CASE-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );

        caseRecord.setCustomer(customer);
        caseRecord.setAppointment(appointment);
        caseRecord.setDescription(
                request.description() != null
                        ? request.description()
                        : request.reason()
        );
        caseRecord.setPriority(CasePriority.MEDIUM);
        caseRecord.setStatus(CaseStatus.OPEN);

        caseRecord = caseRepository.save(caseRecord);

        // Record initial case history
        CaseHistory history = new CaseHistory();

        history.setCaseRecord(caseRecord);
        history.setOldStatus(null);
        history.setNewStatus(CaseStatus.OPEN);
        history.setNotes(
                "Automatically created from appointment "
                        + appointment.getBookingReference()
        );

        historyRepository.save(history);

        return mapToResponse(appointment, caseRecord);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {

        return appointmentRepository.findAll()
                .stream()
                .map(appointment ->
                        mapToResponse(appointment, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(UUID id) {

        Appointment appointment = appointmentRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        CaseRecord caseRecord = caseRepository
                .findByAppointmentId(id)
                .orElse(null);

        return mapToResponse(appointment, caseRecord);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getCustomerAppointments(
            UUID customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException(
                    "Customer not found");
        }

        return appointmentRepository
                .findByCustomerId(customerId)
                .stream()
                .map(a -> mapToResponse(a, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAvailableAppointments(
            UUID branchId,
            LocalDate date) {

        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Cannot check availability for past dates");
        }

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Branch not found"));

        if (!branch.isActive()) {
            throw new IllegalArgumentException(
                    "Branch is inactive");
        }

        return appointmentRepository
                .findByBranchIdAndAppointmentDate(branchId, date)
                .stream()
                .filter(a ->
                        a.getStatus() != AppointmentStatus.CANCELLED)
                .toList();
    }

    @Transactional
    public void cancelAppointment(UUID id) {

        Appointment appointment = appointmentRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        if (appointment.getStatus() ==
                AppointmentStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Appointment already cancelled");
        }

        if (appointment.getStatus() ==
                AppointmentStatus.COMPLETED ||
                appointment.getStatus() ==
                        AppointmentStatus.NO_SHOW) {
            throw new IllegalStateException(
                    "Completed appointments cannot be cancelled");
        }

        appointment.setStatus(
                AppointmentStatus.CANCELLED);

        appointmentRepository.save(appointment);
    }

    private void validateAppointmentTime(
            LocalDate date, LocalTime time) {

        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Appointment date cannot be in the past");
        }

        if (date.equals(LocalDate.now())
                && !time.isAfter(LocalTime.now())) {
            throw new IllegalArgumentException(
                    "Appointment time must be in the future");
        }
    }

    private AppointmentResponse mapToResponse(
            Appointment a, CaseRecord c) {

        return new AppointmentResponse(
                a.getId(),
                a.getBookingReference(),
                a.getCustomer().getId(),
                a.getCustomer().getId(),
                a.getCustomer().getFullName(),
                a.getBranch().getId(),
                a.getBranch().getBranchName(),
                a.getAppointmentDate(),
                a.getStartTime(),
                a.getDescription(),
                a.getDescription(),
                a.getStatus(),
                c.getCaseNumber(),
                c.getDescription(),
                c.getResolution()
        );
    }
}

