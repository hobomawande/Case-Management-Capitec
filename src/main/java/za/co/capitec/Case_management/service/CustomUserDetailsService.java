package za.co.capitec.Case_management.service;

import za.co.capitec.Case_management.repository.StaffRepository;
import za.co.capitec.Case_management.staff.StaffUser;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final StaffRepository staffRepository;

    public CustomUserDetailsService(
            StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {

        StaffUser staff = staffRepository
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
