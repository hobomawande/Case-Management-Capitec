package za.co.capitec.Case_management.Services;

import za.co.capitec.Case_management.Contracts.IStaffService;
import za.co.capitec.Case_management.dto.request.RegisterStaffRequest;
import za.co.capitec.Case_management.dto.response.StaffResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.Repository.IStaffRepository;
import za.co.capitec.Case_management.Staff.StaffRole;
import za.co.capitec.Case_management.Staff.StaffUser;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class StaffService implements IStaffService {

    private final IStaffRepository iStaffRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(
            IStaffRepository iStaffRepository,
            PasswordEncoder passwordEncoder) {

        this.iStaffRepository = iStaffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StaffResponse createStaff(RegisterStaffRequest request) {

        String email = request.email().trim().toLowerCase();

        if (iStaffRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "A Staff account with this email already exists"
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

        StaffUser saved = iStaffRepository.save(staff);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAllStaff() {

        return iStaffRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(UUID id) {

        StaffUser staff = iStaffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );

        return toResponse(staff);
    }

    @Transactional
    public StaffResponse updateStaffRole(UUID id, StaffRole role) {

        StaffUser staff = iStaffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );

        staff.setRole(role);

        return toResponse(iStaffRepository.save(staff));
    }

    @Transactional
    public StaffResponse updateStaffStatus( UUID id, boolean enabled) {

        StaffUser staff = iStaffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );

        staff.setEnabled(enabled);

        return toResponse(iStaffRepository.save(staff));
    }

    public StaffResponse toResponse(StaffUser staff) {

        return new StaffResponse(
                staff.getId(),
                staff.getFullName(),
                staff.getEmail(),
                staff.getRole(),
                staff.isEnabled()
        );
    }
}
