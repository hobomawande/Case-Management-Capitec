package za.co.capitec.Case_management.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.bind.annotation.RequestBody;
import za.co.capitec.Case_management.appointment.Appointment;
import za.co.capitec.Case_management.appointment.AppointmentStatus;
import za.co.capitec.Case_management.branch.Branch;
import za.co.capitec.Case_management.cases.CaseHistory;
import za.co.capitec.Case_management.cases.CasePriority;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.cases.CaseStatus;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.dto.request.UpdateAppointmentRequest;
import za.co.capitec.Case_management.dto.request.AppointmentsUpdate;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;
import za.co.capitec.Case_management.repository.*;
import za.co.capitec.Case_management.staff.StaffRole;
import za.co.capitec.Case_management.staff.StaffUser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final StaffRepository customerRepository;
    private final BranchRepository branchRepository;
    private final CaseRepository caseRepository;
    private final CaseHistoryRepository historyRepository;
    private final EmailService emailService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            StaffRepository customerRepository,
            BranchRepository branchRepository,
            CaseRepository caseRepository,
            CaseHistoryRepository historyRepository,
            EmailService emailService) {

        this.appointmentRepository = appointmentRepository;
        this.customerRepository = customerRepository;
        this.branchRepository = branchRepository;
        this.caseRepository = caseRepository;
        this.historyRepository = historyRepository;
        this.emailService = emailService;
    }

    @Transactional
    public AppointmentResponse bookAppointment(
            AppointmentRequest request) {

        StaffUser customer = customerRepository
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
        appointment.setServiceName(request.serviceName());
        appointment.setStatus(AppointmentStatus.PENDING);
       appointment.setProvince(request.province());
        appointment.setAppointmentReference(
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
        caseRecord.setDescription(
                request.serviceName()
        );
        caseRecord.setPriority(CasePriority.MEDIUM);
        caseRecord.setStatus(CaseStatus.OPEN);

        caseRecord = caseRepository.save(caseRecord);

        CaseHistory history = new CaseHistory();

        history.setCaseRecord(caseRecord);
        history.setOldStatus(null);
        history.setNewStatus(CaseStatus.OPEN);
        history.setNotes(
                "Automatically created from appointment "
                        + appointment.getAppointmentReference()
        );

        historyRepository.save(history);

        String appointmentReference = appointment.getAppointmentReference();
        sendEmailAfterCommit(() ->
                emailService.sendBookingReceived(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointmentReference
                )
        );

  return mapToResponse(appointment, caseRecord);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {


        var list = appointmentRepository.findAll()
                .stream()
                .map(appointment ->
                        mapToResponse(appointment, null))
                .toList();
        return  list.stream().filter(item -> item.status() != AppointmentStatus.DELETED)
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

        var list = appointmentRepository
                .findByCustomerId(customerId)
                .stream()
                .map(a -> mapToResponse(a, null))
                .toList();
        return  list.stream().filter(item -> item.status() != AppointmentStatus.NO_SHOW)
                .toList();
    }

    @Transactional
    public void cancelAppointment(AppointmentsUpdate appointmentsUpdate) {

        Appointment appointment = appointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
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

        StaffUser customer = customerRepository
                .findById(appointment.getCustomer().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        StaffUser user = customerRepository
                .findById(UUID.fromString(appointmentsUpdate.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord caseRecord = caseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                        .orElseThrow(()->
                            new IllegalArgumentException("Case not found")
                        );

        caseRecord.setStatus(CaseStatus.CANCELLED);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord = caseRepository.save(caseRecord);



        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(CaseStatus.OPEN);
        history.setNewStatus(CaseStatus.CANCELLED);
        history.setNotes("Appointment cancelled by " + user.getId() );
        history.setUpdatedBy(user);
        historyRepository.save(history);

        String appointmentReference = appointment.getAppointmentReference();
        sendEmailAfterCommit(() ->
                emailService.sendBookingReceived(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointmentReference
                )
        );

        sendEmailAfterCommit(() ->
                emailService.sendAppointmentCancelled(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );

    }

    @Transactional
    public void deleteAppointment(@RequestBody AppointmentsUpdate appointmentsUpdate) {

        Appointment appointment = appointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        appointment.setStatus(
                AppointmentStatus.DELETED);

        appointmentRepository.save(appointment);

        StaffUser user = customerRepository
                .findById(UUID.fromString(appointmentsUpdate.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord caseRecord = caseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.DELETED);
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord = caseRepository.save(caseRecord);


        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.DELETED);
        history.setNotes("Appointment deleted by " + user.getId() );
        history.setUpdatedBy(user);
        historyRepository.save(history);
    }


    @Transactional
    public void confirmAppointment(AppointmentsUpdate appointmentsUpdate) {

        Appointment appointment = appointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        if (appointment.getStatus() ==
                AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Appointment already confirmed");
        }

        if (appointment.getStatus() ==
                AppointmentStatus.COMPLETED ||
                appointment.getStatus() ==
                        AppointmentStatus.NO_SHOW) {
            throw new IllegalStateException(
                    "Completed appointments cannot be updated");
        }

        appointment.setStatus(
                AppointmentStatus.CONFIRMED);

        appointmentRepository.save(appointment);

        StaffUser customer = customerRepository
                .findById(appointment.getCustomer().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));


        StaffUser user = customerRepository
                .findById(UUID.fromString(appointmentsUpdate.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord caseRecord = caseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.IN_PROGRESS);
        caseRecord.setAssignedTo(user);
        caseRecord = caseRepository.save(caseRecord);


        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(CaseStatus.OPEN);
        history.setNewStatus(CaseStatus.IN_PROGRESS);
        history.setNotes("Appointment confirmed by " + user.getId() );
        history.setUpdatedBy(user);
        historyRepository.save(history);

        sendEmailAfterCommit(() ->
                emailService.sendAppointmentConfirmed(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );

    }

    @Transactional
    public void noshowAppointment(AppointmentsUpdate appointmentsUpdate) {

        Appointment appointment = appointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        appointment.setStatus(AppointmentStatus.NO_SHOW);
        appointmentRepository.save(appointment);

        StaffUser customer = customerRepository
                .findById(appointment.getCustomer().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));
        StaffUser user = customerRepository
                .findById(UUID.fromString(appointmentsUpdate.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord caseRecord = caseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.CANCELLED);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setResolution("Customer did not show up for their appointment");
        caseRecord = caseRepository.save(caseRecord);



        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.NO_SHOW);
        history.setNotes("Customer did not show up :  " + user.getId() );
        history.setUpdatedBy(user);
        historyRepository.save(history);

        sendEmailAfterCommit(() ->
                emailService.sendAppointmentCancelled(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );

    }

    @Transactional
    public void rescheduleAppointment(UUID id, UpdateAppointmentRequest request) {

        Appointment appointment = appointmentRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        if (appointment.getStatus() ==
                AppointmentStatus.COMPLETED || appointment.getStatus() ==
                AppointmentStatus.CANCELLED || appointment.getStatus() ==
                AppointmentStatus.NO_SHOW) {
            throw new IllegalStateException(
                    "Appointment cannot be rescheduled");
        }
       appointment.setServiceName(request.getServiceName());
        appointment.setStartTime(request.getStartTime());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setStatus(AppointmentStatus.RESCHEDULED);
        appointmentRepository.save(appointment);

        StaffUser customer = customerRepository
                .findById(appointment.getCustomer().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        StaffUser user = customerRepository
                .findById(UUID.fromString(request.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord caseRecord = caseRepository.findByAppointmentId(id)
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.RESCHEDULE);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setClosedAt(LocalDateTime.now());
        if(customer.getRole() != StaffRole.CUSTOMER)
         caseRecord.setAssignedTo(user);
        caseRecord = caseRepository.save(caseRecord);


        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.RESCHEDULE);
        history.setNotes("Appointment rescheduled by " + user.getId() );
        history.setUpdatedBy(user);
        historyRepository.save(history);

        sendEmailAfterCommit(() ->
                emailService.rescheduleAppointmentConfirmed(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );

    }


    @Transactional
    public void completeAppointment(AppointmentsUpdate appointmentsUpdate) {

        Appointment appointment = appointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        if (appointment.getStatus() ==
                AppointmentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Appointment already completed");
        }

        if (appointment.getStatus() ==
                AppointmentStatus.COMPLETED ||
                appointment.getStatus() ==
                        AppointmentStatus.NO_SHOW) {
            throw new IllegalStateException(
                    "Completed appointments cannot be updated");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        StaffUser customer = customerRepository
                .findById(appointment.getCustomer().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));
        StaffUser user = customerRepository
                .findById(UUID.fromString(appointmentsUpdate.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord caseRecord = caseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.COMPLETED);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord = caseRepository.save(caseRecord);



        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.COMPLETED);
        history.setNotes("Appointment resolved by " + user.getId() );
        history.setUpdatedBy(user);
        historyRepository.save(history);

        sendEmailAfterCommit(() ->
                emailService.sendAppointmentCompleted(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );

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

        return   new AppointmentResponse(
                a.getId(),
                a.getCustomer().getId(),
                a.getCustomer().getFullName(),
                a.getBranch().getId(),
                a.getBranch().getBranchName(),
                a.getAppointmentDate(),
                a.getStartTime(),
                a.getServiceName(),
                a.getStatus(),
                a.getAppointmentReference(),
                a.getProvince()
        ) ;
    }

    public void sendEmailAfterCommit(Runnable emailAction) {

        TransactionSynchronizationManager
                .registerSynchronization(new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        try {
                            emailAction.run();
                        } catch (Exception e) {
                            System.err.println(
                                    "Appointment email failed: " + e.getMessage()
                            );
                        }
                    }
                });
    }
}

