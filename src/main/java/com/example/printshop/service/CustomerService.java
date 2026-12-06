package com.example.printshop.service;

import com.example.printshop.model.Customer;
import com.example.printshop.repository.CustomerRepository;
import java.util.List;
import org.springframework.stereotype.Service;


@Service
public class CustomerService {

    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    public Customer create(Customer customer) {
        customers.findByEmail(customer.getEmail()).ifPresent(existing -> {
            throw new IllegalArgumentException("A customer with this email already exists");
        });
        return customers.save(customer);
    }

    public List<Customer> search(String text) {
        return (text == null || text.isBlank())
                ? customers.findAll()
                : customers.findByNameContainingIgnoreCase(text);
    }

    public Customer findById(Long id) {
        return customers.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
    }

    public Customer update(Long id, Customer form) {
        Customer existing = findById(id);
        customers.findByEmail(form.getEmail())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new IllegalArgumentException("A customer with this email already exists");
                });
        existing.setName(form.getName());
        existing.setEmail(form.getEmail());
        existing.setPhone(form.getPhone());
        existing.setCompany(form.getCompany());
        return customers.save(existing);
    }
}
