package com.mftplus.model.da;

import com.mftplus.model.entity.Customer;
import com.mftplus.model.entity.Product;
import com.mftplus.model.entity.Sell;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SellDaTest {
    private final SellDa sellDa = new SellDa();
    private final CustomerDa customerDa = new CustomerDa();
    private final ProductDa productDa = new ProductDa();
    private Customer customer;
    private Product product;
    private Sell sell;

    @BeforeEach
    public void init() throws SQLException {
        customer = Customer.builder()
                .name("Ali")
                .family("Mohammadi")
                .phone("09120000000")
                .email("ali@example.com")
                .build();
        customerDa.save(customer);

        product = Product.builder()
                .name("Laptop")
                .brand("Asus")
                .price(45000.0)
                .build();
        productDa.save(product);

        sell = Sell.builder()
                .customerId(customer.getId())
                .productId(product.getId())
                .quantity(2)
                .totalPrice(90000.0)
                .sellDate(LocalDate.now())
                .build();
    }

    @AfterEach
    public void tearDown() throws Exception {
        if (sell != null && sell.getId() != null) {
            try {
                sellDa.deleteById(sell.getId());
            } catch (Exception ignored) {
            }
        }
        if (customer != null && customer.getId() != null) {
            try {
                customerDa.deleteById(customer.getId());
            } catch (Exception ignored) {
            }
        }
        if (product != null && product.getId() != null) {
            try {
                productDa.deleteById(product.getId());
            } catch (Exception ignored) {
            }
        }
        sellDa.close();
        customerDa.close();
        productDa.close();
    }

    @Test
    public void saveTest() throws SQLException {
        sellDa.save(sell);
        Sell found = sellDa.findById(sell.getId());
        assertNotNull(found);
        assertEquals(sell.getCustomerId(), found.getCustomerId());
        assertEquals(sell.getProductId(), found.getProductId());
    }

    @Test
    public void updateTest() throws SQLException {
        sellDa.save(sell);
        sell.setQuantity(5);
        sell.setTotalPrice(225000.0);
        sellDa.update(sell);

        Sell found = sellDa.findById(sell.getId());
        assertNotNull(found);
        assertEquals(5, found.getQuantity());
        assertEquals(225000.0, found.getTotalPrice());
    }

    @Test
    public void deleteTest() throws SQLException {
        sellDa.save(sell);
        sellDa.deleteById(sell.getId());
        assertNull(sellDa.findById(sell.getId()));
        sell.setId(null);
    }

    @Test
    public void findByCustomerIdTest() throws SQLException {
        sellDa.save(sell);
        List<Sell> list = sellDa.findByCustomerId(sell.getCustomerId());
        assertFalse(list.isEmpty());
    }
}