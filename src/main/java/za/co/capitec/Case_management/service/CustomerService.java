package za.co.capitec.Case_management.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.capitec.Case_management.customer.Customer;
import za.co.capitec.Case_management.dto.request.CustomerRequest;
import za.co.capitec.Case_management.repository.CustomerRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;

    @Transactional
    public Customer create(CustomerRequest request) {

        if (repository.existsByEmail(request.email())) {
            throw new IllegalStateException(
                    "Email already registered");
        }

        if (request.idNumber() != null &&
                repository.findByIdNumber(request.idNumber()).isPresent()) {
            throw new IllegalStateException(
                    "ID number already registered");
        }

        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setIdNumber(request.idNumber());

        return repository.save(customer);
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));
    }

    @Transactional(readOnly = true)
    public Customer findByEmail(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"));
    }


}