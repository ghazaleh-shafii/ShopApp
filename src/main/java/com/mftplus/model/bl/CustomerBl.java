package com.mftplus.model.bl;

import com.mftplus.model.da.CustomerDa;
import com.mftplus.model.entity.Customer;

import java.util.List;

public class CustomerBl {
    public void save(Customer customer) throws Exception {
        validate(customer);
        try (CustomerDa customerDa = new CustomerDa()) {
            customerDa.save(customer);
        }
    }

    public void update(Customer customer) throws Exception {
        if (customer == null || customer.getId() == null) {
            throw new IllegalArgumentException("Customer id is required");
        }
        validate(customer);
        try (CustomerDa customerDa = new CustomerDa()) {
            customerDa.update(customer);
        }
    }

    public void deleteById(Long customerId) throws Exception {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer id is required");
        }
        try (CustomerDa customerDa = new CustomerDa()) {
            customerDa.deleteById(customerId);
        }
    }

    public Customer findById(Long customerId) throws Exception {
        try (CustomerDa customerDa = new CustomerDa()) {
            return customerDa.findById(customerId);
        }
    }

    public List<Customer> findAll() throws Exception {
        try (CustomerDa customerDa = new CustomerDa()) {
            return customerDa.findAll();
        }
    }

    public List<Customer> findByFamily(String family) throws Exception {
        try (CustomerDa customerDa = new CustomerDa()) {
            return customerDa.findByFamily(family == null ? "" : family.trim());
        }
    }

    private void validate(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required");
        }
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (customer.getFamily() == null || customer.getFamily().trim().isEmpty()) {
            throw new IllegalArgumentException("Family is required");
        }
    }
}