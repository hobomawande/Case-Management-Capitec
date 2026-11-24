package za.co.capitec.Case_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.Case_management.customer.Customer;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository
        extends JpaRepository<Customer, UUID> {

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByIdNumber(String idNumber);

    boolean existsByEmail(String email);
}