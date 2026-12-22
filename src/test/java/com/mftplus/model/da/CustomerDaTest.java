package com.mftplus.model.da;

import com.mftplus.model.entity.Customer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerDaTest {
    private final CustomerDa customerDa = new CustomerDa();
    private final List<Long> createdIds = new ArrayList<>();
    private Customer customer;

    @BeforeEach
    public void init() {
        customer = Customer.builder()
                .name("Ali")
                .family("Mohammadi")
                .phone("09120000000")
                .email("ali@example.com")
                .build();
    }

    @AfterEach
    public void tearDown() throws Exception {
        for (Long id : createdIds) {
            try {
                customerDa.deleteById(id);
            } catch (Exception ignored) {
            }
        }
        createdIds.clear();
        customerDa.close();
    }

    @Test
    public void saveTest() throws SQLException {
        customerDa.save(customer);
        createdIds.add(customer.getId());
        Customer found = customerDa.findById(customer.getId());
        assertNotNull(found);
        assertEquals(customer.getId(), found.getId());
        assertEquals(customer.getName(), found.getName());
        assertEquals(customer.getFamily(), found.getFamily());
        assertEquals(customer.getPhone(), found.getPhone());
        assertEquals(customer.getEmail(), found.getEmail());
    }

    @Test
    public void updateTest() throws SQLException {
        customerDa.save(customer);
        createdIds.add(customer.getId());
        customer.setName("Reza");
        customer.setPhone("09121111111");
        customerDa.update(customer);

        Customer found = customerDa.findById(customer.getId());
        assertNotNull(found);
        assertEquals("Reza", found.getName());
        assertEquals("09121111111", found.getPhone());
    }

    @Test
    public void deleteTest() throws SQLException {
        customerDa.save(customer);
        customerDa.deleteById(customer.getId());
        assertNull(customerDa.findById(customer.getId()));
    }

    @Test
    public void findByFamilyTest() throws SQLException {
        customerDa.save(customer);
        createdIds.add(customer.getId());
        List<Customer> list = customerDa.findByFamily("Moham");
        assertFalse(list.isEmpty());
    }
}