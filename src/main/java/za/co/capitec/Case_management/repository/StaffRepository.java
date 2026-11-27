package za.co.capitec.Case_management.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.staff.StaffRole;
import za.co.capitec.Case_management.staff.StaffUser;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface StaffRepository
        extends JpaRepository<StaffUser, UUID> {

    Optional<StaffUser> findByEmail(String email);

    List<StaffUser> findByRoleAndEnabledTrue(
            StaffRole role
    );
    boolean existsByEmailIgnoreCase(String email);
}