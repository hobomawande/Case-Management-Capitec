package za.co.capitec.Case_management.Services;

import za.co.capitec.Case_management.Repository.IStaffRepository;
import za.co.capitec.Case_management.Staff.StaffUser;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final IStaffRepository iStaffRepository;

    public CustomUserDetailsService(
            IStaffRepository iStaffRepository) {
        this.iStaffRepository = iStaffRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {

        StaffUser staff = iStaffRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Staff account not found"
                        )
                );

        return User.builder()
                .username(staff.getEmail())
                .password(staff.getPasswordHash())
                .authorities("ROLE_" + staff.getRole().name())
                .disabled(!staff.isEnabled())
                .build();
    }
}
