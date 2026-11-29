package service;

import za.co.capitec.Case_management.Appointment.Appointment;
import za.co.capitec.Case_management.Appointment.AppointmentStatus;
import za.co.capitec.Case_management.Branch.Branch;
import za.co.capitec.Case_management.Contracts.IAppointmentService;
import za.co.capitec.Case_management.Repository.*;
import za.co.capitec.Case_management.Services.AppointmentService;
import za.co.capitec.Case_management.Staff.StaffUser;
import za.co.capitec.Case_management.Contracts.IEmailService;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private IAppointmentRepository appointmentRepository;

    @Mock
    private IStaffRepository customerRepository;

    @Mock
    private IBranchRepository branchRepository;

    @Mock
    private ICaseRepository caseRepository;

    @Mock
    private ICaseHistoryRepository historyRepository;

    @Mock
    private IEmailService emailService;

    @InjectMocks
    private AppointmentService appointmentService;

    private UUID appointmentId;
    private UUID customerId;

    private Appointment appointment;
    private StaffUser customer;
    private Branch branch;

    @BeforeEach
    void setUp() {

        appointmentId = UUID.randomUUID();
        customerId = UUID.randomUUID();

        appointment = mock(Appointment.class);
        customer = mock(StaffUser.class);
        branch = mock(Branch.class);

    }

    @Test
    void getAllAppointments_ShouldReturnAllAppointments() {

        Appointment appointment1 = createAppointment(
                AppointmentStatus.PENDING);

        Appointment appointment2 = createAppointment(
                AppointmentStatus.CONFIRMED);

        when(appointmentRepository.findAll())
                .thenReturn(List.of(appointment1, appointment2));

        List<AppointmentResponse> response =
                appointmentService.getAllAppointments();

        assertNotNull(response);
        assertEquals(2, response.size());

        verify(appointmentRepository, times(1))
                .findAll();
    }

    @Test
    void getAllAppointments_ShouldExcludeDeletedAppointments() {

        Appointment active = createAppointment(
                AppointmentStatus.PENDING);

        Appointment deleted = createAppointment(
                AppointmentStatus.DELETED);

        when(appointmentRepository.findAll())
                .thenReturn(List.of(active, deleted));

        List<AppointmentResponse> response =
                appointmentService.getAllAppointments();

        assertEquals(1, response.size());

        assertNotEquals(
                AppointmentStatus.DELETED,
                response.get(0).status()
        );
    }

    @Test
    void getAppointment_ShouldReturnAppointment_WhenFound() {

        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(appointment));

        when(caseRepository.findByAppointmentId(appointmentId))
                .thenReturn(Optional.empty());

        mockAppointmentDetails();

        AppointmentResponse response =
                appointmentService.getAppointment(appointmentId);

        assertNotNull(response);

        assertEquals(appointmentId, response.id());

        verify(appointmentRepository, times(1))
                .findById(appointmentId);
    }

    @Test
    void getAppointment_ShouldThrowException_WhenNotFound() {

        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> appointmentService.getAppointment(appointmentId)
                );

        assertEquals(
                "Appointment not found",
                exception.getMessage()
        );

        verify(caseRepository, never())
                .findByAppointmentId(any());
    }

    @Test
    void getCustomerAppointments_ShouldReturnAppointments() {

        Appointment appointment1 = createAppointment(
                AppointmentStatus.PENDING);

        Appointment appointment2 = createAppointment(
                AppointmentStatus.CONFIRMED);

        when(customerRepository.existsById(customerId))
                .thenReturn(true);

        when(appointmentRepository.findByCustomerId(customerId))
                .thenReturn(List.of(appointment1, appointment2));

        List<AppointmentResponse> response =
                appointmentService.getCustomerAppointments(customerId);

        assertNotNull(response);
        assertEquals(2, response.size());

        verify(customerRepository, times(1))
                .existsById(customerId);

        verify(appointmentRepository, times(1))
                .findByCustomerId(customerId);
    }

    @Test
    void getCustomerAppointments_ShouldThrowException_WhenCustomerNotFound() {

        when(customerRepository.existsById(customerId))
                .thenReturn(false);

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> appointmentService.getCustomerAppointments(customerId)
                );

        assertEquals(
                "Customer not found",
                exception.getMessage()
        );

        verify(appointmentRepository, never())
                .findByCustomerId(any());
    }

    @Test
    void getCustomerAppointments_ShouldExcludeNoShowAppointments() {

        Appointment active = createAppointment(
                AppointmentStatus.CONFIRMED);

        Appointment noShow = createAppointment(
                AppointmentStatus.NO_SHOW);

        when(customerRepository.existsById(customerId))
                .thenReturn(true);

        when(appointmentRepository.findByCustomerId(customerId))
                .thenReturn(List.of(active, noShow));

        List<AppointmentResponse> response =
                appointmentService.getCustomerAppointments(customerId);

        assertEquals(1, response.size());

        assertNotEquals(
                AppointmentStatus.NO_SHOW,
                response.get(0).status()
        );
    }

    @Test
    void validateAppointmentTime_ShouldAcceptFutureDate() {

        LocalDate futureDate = LocalDate.now().plusDays(5);

        LocalTime time = LocalTime.of(10, 0);

        assertDoesNotThrow(() ->
                appointmentService.validateAppointmentTime(
                        futureDate,
                        time
                )
        );
    }

    @Test
    void validateAppointmentTime_ShouldThrowException_WhenDateIsPast() {

        LocalDate pastDate = LocalDate.now().minusDays(1);

        LocalTime time = LocalTime.of(10, 0);

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> appointmentService.validateAppointmentTime(
                                pastDate,
                                time
                        )
                );

        assertEquals(
                "Appointment date cannot be in the past",
                exception.getMessage()
        );
    }

    @Test
    void validateAppointmentTime_ShouldRejectPastTimeToday() {

        LocalDate today = LocalDate.now();

        LocalTime pastTime = LocalTime.MIDNIGHT;

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> appointmentService.validateAppointmentTime(
                                today,
                                pastTime
                        )
                );

        assertEquals(
                "Appointment time must be in the future",
                exception.getMessage()
        );
    }

    @Test
    void mapToResponse_ShouldReturnCorrectResponse() {

        mockAppointmentDetails();

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.PENDING);

        AppointmentResponse response =
                appointmentService.mapToResponse(appointment, null);

        assertNotNull(response);

        assertEquals(appointmentId, response.id());

        assertEquals(customerId, response.customerId());

        assertEquals(
                "John Doe",
                response.customerName()
        );

        assertEquals(
                AppointmentStatus.PENDING,
                response.status()
        );
    }

    @Test
    void getAllAppointments_ShouldNotSendEmails() {

        when(appointmentRepository.findAll())
                .thenReturn(List.of());

        appointmentService.getAllAppointments();

        verifyNoInteractions(emailService);
    }

    private Appointment createAppointment(AppointmentStatus status) {

        Appointment a = mock(Appointment.class);

        when(a.getId()).thenReturn(UUID.randomUUID());

        when(a.getCustomer()).thenReturn(customer);

        when(a.getBranch()).thenReturn(branch);

        when(a.getAppointmentDate())
                .thenReturn(LocalDate.now().plusDays(2));

        when(a.getStartTime())
                .thenReturn(LocalTime.of(10, 0));

        when(a.getServiceName())
                .thenReturn("Account Opening");

        when(a.getStatus()).thenReturn(status);

        when(a.getAppointmentReference())
                .thenReturn("APT-12345678");

        when(a.getProvince()).thenReturn("Gauteng");

        when(customer.getId()).thenReturn(customerId);

        when(customer.getFullName()).thenReturn("John Doe");

        when(branch.getId()).thenReturn(UUID.randomUUID());

        when(branch.getBranchName()).thenReturn("Johannesburg Branch");

        return a;
    }

    private void mockAppointmentDetails() {

        when(appointment.getId()).thenReturn(appointmentId);

        when(appointment.getCustomer()).thenReturn(customer);

        when(appointment.getBranch()).thenReturn(branch);

        when(appointment.getAppointmentDate())
                .thenReturn(LocalDate.now().plusDays(2));

        when(appointment.getStartTime())
                .thenReturn(LocalTime.of(10, 0));

        when(appointment.getServiceName())
                .thenReturn("Account Opening");

        when(appointment.getAppointmentReference())
                .thenReturn("APT-12345678");

        when(appointment.getProvince()).thenReturn("Gauteng");

        when(customer.getId()).thenReturn(customerId);

        when(customer.getFullName()).thenReturn("John Doe");

        when(branch.getId()).thenReturn(UUID.randomUUID());

        when(branch.getBranchName()).thenReturn("Johannesburg Branch");
    }
}
