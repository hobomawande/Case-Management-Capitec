package za.co.capitec.Case_management.Repository;


import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.Staff.StaffRole;
import za.co.capitec.Case_management.Staff.StaffUser;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface IStaffRepository
        extends JpaRepository<StaffUser, UUID> {

    Optional<StaffUser> findByEmail(String email);

    List<StaffUser> findByRoleAndEnabledTrue(
            StaffRole role
    );
    boolean existsByEmailIgnoreCase(String email);
}