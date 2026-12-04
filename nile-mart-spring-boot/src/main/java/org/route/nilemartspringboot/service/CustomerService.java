package org.route.nilemartspringboot.service;

import lombok.extern.slf4j.Slf4j;
import org.route.nilemartspringboot.exception.CustomerException;
import org.route.nilemartspringboot.model.Customer;
import org.route.nilemartspringboot.repository.customer.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * Finds a customer entity by its id, for services that need the entity rather than a response.
     *
     * @param id the customer id
     * @return the matching customer
     * @throws CustomerException with {@link HttpStatus#NOT_FOUND} if the customer does not exist
     */
    Customer findCustomer(Integer id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("customer with id: {} not found", id);
                    return new CustomerException("Customer with id: " + id + " not found", HttpStatus.NOT_FOUND);
                });
    }
}
