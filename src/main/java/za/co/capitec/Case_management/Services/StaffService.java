package za.co.capitec.Case_management.Services;

import lombok.extern.slf4j.Slf4j;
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

@Slf4j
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
        log.info("**** validating incoming data *****");
        String email = request.email().trim().toLowerCase();
        log.info("**** checking conflicting records *****");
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
        log.info("**** saving user details *****");
        StaffUser saved = iStaffRepository.save(staff);
        log.info("==== Completed operation : create user=== ");
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAllStaff() {
        log.info("**** retrieving all user information *****");
        log.info("==== Completed operation : get all users === ");
        return iStaffRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(UUID id) {
        log.info("**** retrieving user information *****");
        StaffUser staff = iStaffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );
        log.info("==== Completed operation : getUserById === ");
        return toResponse(staff);
    }

    @Transactional
    public StaffResponse updateStaffRole(UUID id, StaffRole role) {
        log.info("**** retrieving user information *****");
        StaffUser staff = iStaffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );
        log.info("**** updating user role *****");
        staff.setRole(role);
        log.info("==== Completed operation : updateUserRole === ");
        return toResponse(iStaffRepository.save(staff));
    }

    @Transactional
    public StaffResponse updateStaffStatus( UUID id, boolean enabled) {
        log.info("**** retrieving user information *****");
        StaffUser staff = iStaffRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );
        log.info("**** updating user status *****");
        staff.setEnabled(enabled);
        log.info("==== Completed operation : updateUserStatus=== ");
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
