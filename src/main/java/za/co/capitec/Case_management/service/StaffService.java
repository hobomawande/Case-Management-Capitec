package za.co.capitec.Case_management.service;

import za.co.capitec.Case_management.dto.request.RegisterStaffRequest;
import za.co.capitec.Case_management.dto.response.StaffResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.repository.StaffRepository;
import za.co.capitec.Case_management.staff.StaffRole;
import za.co.capitec.Case_management.staff.StaffUser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(
            StaffRepository staffRepository,
            PasswordEncoder passwordEncoder) {

        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StaffResponse createStaff(RegisterStaffRequest request) {

        String email = request.email().trim().toLowerCase();

        if (staffRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "A staff account with this email already exists"
            );
        }

        StaffUser staff = new StaffUser();

        staff.setFullName(request.fullName().trim());
        staff.setEmail(email);
        staff.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        staff.setRole(request.role());
        staff.setEnabled(true);
        staff.setCreatedAt(LocalDateTime.now());

        StaffUser saved = staffRepository.save(staff);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAllStaff() {

        return staffRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(UUID id) {

        StaffUser staff = staffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );

        return toResponse(staff);
    }

    @Transactional
    public StaffResponse updateStaffRole(
            UUID id, StaffRole role) {

        StaffUser staff = staffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );

        staff.setRole(role);

        return toResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffResponse updateStaffStatus(
            UUID id, boolean enabled) {

        StaffUser staff = staffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );

        staff.setEnabled(enabled);

        return toResponse(staffRepository.save(staff));
    }

    private StaffResponse toResponse(StaffUser staff) {

        return new StaffResponse(
                staff.getId(),
                staff.getFullName(),
                staff.getEmail(),
                staff.getRole(),
                staff.isEnabled()
        );
    }
}
