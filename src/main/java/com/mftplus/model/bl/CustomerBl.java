package com.mftplus.model.bl;

import com.mftplus.model.da.CustomerDa;
import com.mftplus.model.entity.Customer;

import java.util.List;

public class CustomerBl {
    public void save(Customer customer) throws Exception {
        try (CustomerDa customerDa = new CustomerDa()) {
            // Business Logic
            customerDa.save(customer);
        }
    }

    public void update(Customer customer) throws Exception {
        try (CustomerDa customerDa = new CustomerDa()) {
            customerDa.update(customer);
        }
    }

    public void deleteById(Long customerId) throws Exception {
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
            return customerDa.findByFamily(family);
        }
    }
}