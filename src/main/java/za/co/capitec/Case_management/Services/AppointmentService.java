package za.co.capitec.Case_management.Services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.bind.annotation.RequestBody;
import za.co.capitec.Case_management.Appointment.Appointment;
import za.co.capitec.Case_management.Appointment.AppointmentStatus;
import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.cases.CaseHistory;
import za.co.capitec.Case_management.cases.CasePriority;
import za.co.capitec.Case_management.cases.CaseRecord;
import za.co.capitec.Case_management.cases.CaseStatus;
import za.co.capitec.Case_management.Contracts.IAppointmentService;
import za.co.capitec.Case_management.Contracts.IEmailService;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.dto.request.UpdateAppointmentRequest;
import za.co.capitec.Case_management.dto.request.AppointmentsUpdate;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;
import za.co.capitec.Case_management.Repository.*;
import za.co.capitec.Case_management.Staff.StaffRole;
import za.co.capitec.Case_management.Staff.StaffUser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
@Slf4j
@Service
public class AppointmentService implements IAppointmentService {

    private final IAppointmentRepository iAppointmentRepository;
    private final IStaffRepository customerRepository;
    private final IBranchRepository iBranchRepository;
    private final ICaseRepository iCaseRepository;
    private final ICaseHistoryRepository historyRepository;
    private final IEmailService emailService;

    public AppointmentService(
            IAppointmentRepository iAppointmentRepository,
            IStaffRepository customerRepository,
            IBranchRepository iBranchRepository,
            ICaseRepository iCaseRepository,
            ICaseHistoryRepository historyRepository,
            IEmailService emailService) {

        this.iAppointmentRepository = iAppointmentRepository;
        this.customerRepository = customerRepository;
        this.iBranchRepository = iBranchRepository;
        this.iCaseRepository = iCaseRepository;
        this.historyRepository = historyRepository;
        this.emailService = emailService;
    }

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {
    log.info(" ** retrieving customer information **");
        StaffUser customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));
        log.info(" ** retrieving branch information **");
        Branch branch = iBranchRepository
                .findById(request.getBranchId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Branch not found"));

        if (!branch.isActive()) {
            throw new IllegalArgumentException(
                    "Branch is not active");
        }
        log.info(" ** validating date and time for appointment **");
        validateAppointmentTime(
                request.getAppointmentDate(),
                request.getStartTime()
        );
        log.info(" ** checking for duplicates **");
        boolean occupied =
                iAppointmentRepository
                        .existsByBranchIdAndAppointmentDateAndStartTimeAndStatusNot(
                                branch.getId(),
                                request.getAppointmentDate(),
                                request.getStartTime(),
                                AppointmentStatus.CANCELLED
                        );

        if (occupied) {
            throw new IllegalStateException(
                    "Appointment slot is already booked");
        }
        log.info(" ** preparing appointment record information **");
        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setBranch(branch);
        appointment.setAppointmentDate(
                request.getAppointmentDate());
        appointment.setStartTime(request.getStartTime());
        appointment.setServiceName(request.getServiceName());
        appointment.setStatus(AppointmentStatus.PENDING);
       appointment.setProvince(request.getProvince());
        appointment.setAppointmentReference(
                "APT-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );
        log.info(" ** saving appointment **");
        appointment = iAppointmentRepository.save(appointment);

        log.info(" ** building case record details **");
        CaseRecord caseRecord = new CaseRecord();

        caseRecord.setCaseNumber(
                "CASE-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase()
        );

        caseRecord.setCustomer(customer);
        caseRecord.setAppointment(appointment);
        caseRecord.setDescription(
                request.getServiceName()
        );
        caseRecord.setPriority(CasePriority.MEDIUM);
        caseRecord.setStatus(CaseStatus.OPEN);

        log.info(" ** saving case record **");
        caseRecord = iCaseRepository.save(caseRecord);

        log.info(" **building case history information **");
        CaseHistory history = new CaseHistory();

        history.setCaseRecord(caseRecord);
        history.setOldStatus(null);
        history.setNewStatus(CaseStatus.OPEN);
        history.setNotes(
                "Automatically created from Appointment "
                        + appointment.getAppointmentReference()
        );
        log.info(" ** saving case history **");
        historyRepository.save(history);

        log.info(" ** sending booking notification to customer**");
        String appointmentReference = appointment.getAppointmentReference();
        sendEmailAfterCommit(() ->
                emailService.sendBookingReceived(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointmentReference
                )
        );
        log.info("====== appointment create successfully ==========");
    return mapToResponse(appointment, caseRecord);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {

        log.info(" ** retrieving all appointments **");
        var list = iAppointmentRepository.findAll()
                .stream()
                .map(appointment ->
                        mapToResponse(appointment, null))
                .toList();
        log.info("==== Completed operation : get all appointments === ");
        return  list.stream().filter(item -> item.status() != AppointmentStatus.DELETED)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(UUID id) {
        log.info(" ** retrieving appointment **");
        Appointment appointment = iAppointmentRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        CaseRecord caseRecord = iCaseRepository
                .findByAppointmentId(id)
                .orElse(null);

        log.info("==== Completed operation : get appointment by id === ");
        return mapToResponse(appointment, caseRecord);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getCustomerAppointments(UUID customerId) {
        log.info(" ** retrieving appointments belonging to a customer **");
        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException(
                    "Customer not found");
        }

        var list = iAppointmentRepository
                .findByCustomerId(customerId)
                .stream()
                .map(a -> mapToResponse(a, null))
                .toList();
        log.info("==== Starting operation : get all appointments of a user === ");
        return  list.stream().filter(item -> item.status() != AppointmentStatus.NO_SHOW)
                .toList();
    }

    @Transactional
    public void cancelAppointment(AppointmentsUpdate appointmentsUpdate) {
        log.info(" ** retrieving appointment for cancellation **");
        Appointment appointment = iAppointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));
        log.info(" ** checking eligibility for cancellation **");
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
        log.info(" ** cancelling the appointment **");
        appointment.setStatus(
                AppointmentStatus.CANCELLED);
        log.info(" ** saving cancelled appointment **");
        iAppointmentRepository.save(appointment);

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

        log.info(" ** updating case record for the cancelled appointment **");
        CaseRecord caseRecord = iCaseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                        .orElseThrow(()->
                            new IllegalArgumentException("Case not found")
                        );

        caseRecord.setStatus(CaseStatus.CANCELLED);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        log.info(" ** saving case record for cancelled appointment **");
        caseRecord = iCaseRepository.save(caseRecord);


        log.info(" ** updating case history for cancelled appointment **");
        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(CaseStatus.OPEN);
        history.setNewStatus(CaseStatus.CANCELLED);
        history.setNotes("Appointment cancelled by " + user.getId() );
        history.setUpdatedBy(user);
        log.info(" ** saving case history for cancelled appointment **");
        historyRepository.save(history);

        log.info(" ** sending notification to customer **");
        sendEmailAfterCommit(() ->
                emailService.sendAppointmentCancelled(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );
        log.info("==== Completed operation : cancel appointment === ");
    }

    @Transactional
    public void deleteAppointment(@RequestBody AppointmentsUpdate appointmentsUpdate) {
        log.info(" ** retrieving appointment information **");
        Appointment appointment = iAppointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        appointment.setStatus(
                AppointmentStatus.DELETED);
        log.info(" ** saving deleted appointment **");
        iAppointmentRepository.save(appointment);

        StaffUser user = customerRepository
                .findById(UUID.fromString(appointmentsUpdate.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));
        log.info(" ** updating case record of deleted appointment  **");
        CaseRecord caseRecord = iCaseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.DELETED);
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        log.info(" ** saving case record for deleted appointment  **");
        caseRecord = iCaseRepository.save(caseRecord);

        log.info(" ** updating case history for deleted appointment **");
        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.DELETED);
        history.setNotes("Appointment deleted by " + user.getId() );
        history.setUpdatedBy(user);
        log.info(" ** saving deleted appointment**");
        historyRepository.save(history);
        log.info("==== Completed operation : delete appointment === ");
    }


    @Transactional
    public void confirmAppointment(AppointmentsUpdate appointmentsUpdate) {
        log.info(" ** retrieving apointment information **");
        Appointment appointment = iAppointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));
        log.info(" ** checking eligibility to confirm **");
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
        log.info(" ** saving confirmed appointment **");
        iAppointmentRepository.save(appointment);

        StaffUser customer = customerRepository
                .findById(appointment.getCustomer().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        log.info(" ** updating case record for the appointment**");
        StaffUser user = customerRepository
                .findById(UUID.fromString(appointmentsUpdate.getUserId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));

        CaseRecord caseRecord = iCaseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.IN_PROGRESS);
        caseRecord.setAssignedTo(user);
        log.info(" ** saving case record for confirmed appointment**");
        caseRecord = iCaseRepository.save(caseRecord);

        log.info(" ** updating case history **");
        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(CaseStatus.OPEN);
        history.setNewStatus(CaseStatus.IN_PROGRESS);
        history.setNotes("Appointment confirmed by " + user.getId() );
        history.setUpdatedBy(user);
        log.info(" ** saving case history for confirmed appointment  **");
        historyRepository.save(history);
        log.info(" ** notifying the customer about the appoint status **");
        sendEmailAfterCommit(() ->
                emailService.sendAppointmentConfirmed(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );
        log.info("==== Completed operation : confirm appointment === ");
    }

    @Transactional
    public void noshowAppointment(AppointmentsUpdate appointmentsUpdate) {
        log.info(" ** retrieving apointment information **");
        Appointment appointment = iAppointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));
        log.info(" ** saving appointment as no show **");
        appointment.setStatus(AppointmentStatus.NO_SHOW);
        iAppointmentRepository.save(appointment);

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
        log.info(" ** updating case record for the appointment **");
        CaseRecord caseRecord = iCaseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );
        log.info(" ** saving case record for no show customer **");
        caseRecord.setStatus(CaseStatus.NO_SHOW);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setResolution("Customer did not show up for their Appointment");
        caseRecord = iCaseRepository.save(caseRecord);


        log.info(" ** updating case history for the appointment **");
        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.NO_SHOW);
        history.setNotes("Customer did not show up :  " + user.getId() );
        history.setUpdatedBy(user);
        log.info(" ** saving case history for a no show customer **");
        historyRepository.save(history);

        log.info(" ** notifying the customer about status of their appointment **");
        sendEmailAfterCommit(() ->
                emailService.sendAppointmentCancelled(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );
        log.info("==== Completed operation : no_show appointment === ");
    }

    @Transactional
    public void rescheduleAppointment(UUID id, UpdateAppointmentRequest request) {
        log.info(" ** retrieving apointment information **");
        Appointment appointment = iAppointmentRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));
        log.info(" ** checking eligibility for rescheduling **");
        if (appointment.getStatus() ==
                AppointmentStatus.COMPLETED || appointment.getStatus() ==
                AppointmentStatus.CANCELLED || appointment.getStatus() ==
                AppointmentStatus.NO_SHOW) {
            throw new IllegalStateException(
                    "Appointment cannot be rescheduled");
        }
        log.info(" ** rescheduling the appointment **");
       appointment.setServiceName(request.getServiceName());
        appointment.setStartTime(request.getStartTime());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setStatus(AppointmentStatus.RESCHEDULED);
        log.info(" ** saving rescheduled appointment **");
        iAppointmentRepository.save(appointment);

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

        log.info(" ** updating case record for the rescheduled appointment **");
        CaseRecord caseRecord = iCaseRepository.findByAppointmentId(id)
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.RESCHEDULE);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setClosedAt(LocalDateTime.now());
        if(customer.getRole() != StaffRole.CUSTOMER)
         caseRecord.setAssignedTo(user);
        log.info(" ** saving case record for rescheduled **");
        caseRecord = iCaseRepository.save(caseRecord);

        log.info(" ** updating case history for rescheduled appointment **");
        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.RESCHEDULE);
        history.setNotes("Appointment rescheduled by " + user.getId() );
        log.info(" ** saving case history for rescheduled appointment **");
        history.setUpdatedBy(user);
        historyRepository.save(history);
        log.info(" ** notifying customer about status of their appointment **");
        sendEmailAfterCommit(() ->
                emailService.rescheduleAppointmentConfirmed(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );
        log.info("==== Completed operation : reschedule appointment === ");
    }


    @Transactional
    public void completeAppointment(AppointmentsUpdate appointmentsUpdate) {
        log.info(" ** retrieving apointment information **");
        Appointment appointment = iAppointmentRepository
                .findById(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        log.info(" ** checking for eligibility to complete appointment **");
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
        log.info(" ** completing appointment **");
        appointment.setStatus(AppointmentStatus.COMPLETED);
        iAppointmentRepository.save(appointment);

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
        log.info(" ** updating case record for the completed appointment **");
        CaseRecord caseRecord = iCaseRepository.findByAppointmentId(UUID.fromString(appointmentsUpdate.getAppointmentId()))
                .orElseThrow(()->
                        new IllegalArgumentException("Case not found")
                );

        caseRecord.setStatus(CaseStatus.COMPLETED);
        caseRecord.setClosedAt(LocalDateTime.now());
        caseRecord.setAssignedTo(user);
        caseRecord.setClosedAt(LocalDateTime.now());
        log.info(" ** saving case record for completed appointment **");
        caseRecord = iCaseRepository.save(caseRecord);


        log.info(" ** updating case history for completed appointment **");
        CaseHistory history = historyRepository.findByCaseRecordIdOrderByCreatedAtDesc(caseRecord.getId()).getFirst();
        if(history == null){
            throw new IllegalStateException(
                    "Case history not available");
        }
        history.setOldStatus(history.getNewStatus());
        history.setNewStatus(CaseStatus.COMPLETED);
        history.setNotes("Appointment resolved by " + user.getId() );
        history.setUpdatedBy(user);
        log.info(" ** saving case history for completed appointment **");
        historyRepository.save(history);

        log.info(" ** notifying the customer about status of appointment **");
        sendEmailAfterCommit(() ->
                emailService.sendAppointmentCompleted(
                        customer.getEmail(),
                        customer.getFullName(),
                        appointment.getAppointmentReference()
                )
        );
        log.info("==== Completed operation : complete appointment === ");
    }

    public void validateAppointmentTime(LocalDate date, LocalTime time) {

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

    public AppointmentResponse mapToResponse(Appointment a, CaseRecord c) {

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

