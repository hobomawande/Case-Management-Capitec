package controllerTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import za.co.capitec.Case_management.controller.AppointmentController;
import za.co.capitec.Case_management.dto.request.AppointmentRequest;
import za.co.capitec.Case_management.dto.response.AppointmentResponse;
import za.co.capitec.Case_management.service.AppointmentService;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentControllerTest {

    @Mock
    private AppointmentService appointmentService;

    @InjectMocks
    private AppointmentController appointmentController;

    private UUID appointmentId;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        appointmentId = UUID.randomUUID();
        customerId = UUID.randomUUID();
    }

    @Test
    void shouldBookAppointmentSuccessfully() {

        AppointmentRequest request = mock(AppointmentRequest.class);
        AppointmentResponse response = mock(AppointmentResponse.class);

        when(appointmentService.bookAppointment(request))
                .thenReturn(response);

        ResponseEntity<AppointmentResponse> result =
                appointmentController.book(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());

        verify(appointmentService, times(1))
                .bookAppointment(request);
    }

    @Test
    void shouldGetAllAppointmentsSuccessfully() {

        List<AppointmentResponse> appointments =
                List.of(
                        mock(AppointmentResponse.class),
                        mock(AppointmentResponse.class)
                );

        when(appointmentService.getAllAppointments())
                .thenReturn(appointments);

        ResponseEntity<List<AppointmentResponse>> result =
                appointmentController.getAll();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(2, result.getBody().size());
        assertEquals(appointments, result.getBody());

        verify(appointmentService, times(1))
                .getAllAppointments();
    }

    @Test
    void shouldReturnAppointmentById() {

        AppointmentResponse response =
                mock(AppointmentResponse.class);

        when(appointmentService.getAppointment(appointmentId))
                .thenReturn(response);

        ResponseEntity<AppointmentResponse> result =
                appointmentController.getById(appointmentId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());

        verify(appointmentService)
                .getAppointment(appointmentId);
    }

    @Test
    void shouldReturnAppointmentsByCustomerId() {

        List<AppointmentResponse> appointments =
                List.of(
                        mock(AppointmentResponse.class),
                        mock(AppointmentResponse.class)
                );

        when(appointmentService.getCustomerAppointments(customerId))
                .thenReturn(appointments);

        ResponseEntity<List<AppointmentResponse>> result =
                appointmentController.getByCustomer(customerId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(2, result.getBody().size());

        verify(appointmentService)
                .getCustomerAppointments(customerId);
    }

    @Test
    void shouldCancelAppointmentSuccessfully() {

        doNothing().when(appointmentService)
                .cancelAppointment(appointmentId);

        ResponseEntity<Void> result =
                appointmentController.cancel(appointmentId);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertNull(result.getBody());

        verify(appointmentService, times(1))
                .cancelAppointment(appointmentId);
    }

    @Test
    void shouldReturnEmptyListWhenNoAppointmentsExist() {

        when(appointmentService.getAllAppointments())
                .thenReturn(List.of());

        ResponseEntity<List<AppointmentResponse>> result =
                appointmentController.getAll();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertTrue(result.getBody().isEmpty());
    }
}
