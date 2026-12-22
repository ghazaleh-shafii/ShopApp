package com.mftplus.model.da;

import com.mftplus.model.entity.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProductDaTest {
    private final ProductDa productDa = new ProductDa();
    private final List<Long> createdIds = new ArrayList<>();
    private Product product;

    @BeforeEach
    public void init() {
        product = Product.builder()
                .name("Laptop")
                .brand("Asus")
                .price(45000.0)
                .build();
    }

    @AfterEach
    public void tearDown() throws Exception {
        for (Long id : createdIds) {
            try {
                productDa.deleteById(id);
            } catch (Exception ignored) {
            }
        }
        createdIds.clear();
        productDa.close();
    }

    @Test
    public void saveTest() throws SQLException {
        productDa.save(product);
        createdIds.add(product.getId());
        Product foundProduct = productDa.findById(product.getId());
        assertEquals(product.getId(), foundProduct.getId());
        assertEquals(product.getName(), foundProduct.getName());
        assertEquals(product.getBrand(), foundProduct.getBrand());
        assertEquals(product.getPrice(), foundProduct.getPrice());
    }

    @Test
    public void updateTest() throws SQLException {
        productDa.save(product);
        createdIds.add(product.getId());
        product.setName("Mobile");
        product.setBrand("Samsung");
        product.setPrice(30000.0);
        productDa.update(product);

        Product foundProduct = productDa.findById(product.getId());
        assertEquals(product.getId(), foundProduct.getId());
        assertEquals("Mobile", foundProduct.getName());
        assertEquals("Samsung", foundProduct.getBrand());
        assertEquals(30000.0, foundProduct.getPrice());
    }

    @Test
    public void deleteTest() throws SQLException {
        productDa.save(product);
        productDa.deleteById(product.getId());

        Product foundProduct = productDa.findById(product.getId());
        assertNull(foundProduct);
    }

    @Test
    public void findByIdTest() throws SQLException {
        productDa.save(product);
        createdIds.add(product.getId());
        Product foundProduct = productDa.findById(product.getId());
        assertEquals(product.getId(), foundProduct.getId());
        assertEquals(product.getName(), foundProduct.getName());
        assertEquals(product.getBrand(), foundProduct.getBrand());
        assertEquals(product.getPrice(), foundProduct.getPrice());
    }

    @Test
    public void findAllTest() throws SQLException {
        Product p1 = Product.builder().name("Laptop").brand("Asus").price(45000.0).build();
        Product p2 = Product.builder().name("Laptop").brand("Asus").price(45000.0).build();
        Product p3 = Product.builder().name("Laptop").brand("Asus").price(45000.0).build();
        productDa.save(p1);
        productDa.save(p2);
        productDa.save(p3);
        createdIds.add(p1.getId());
        createdIds.add(p2.getId());
        createdIds.add(p3.getId());

        List<Product> foundProducts = productDa.findAll();
        assertTrue(foundProducts.size() >= 3);
    }

    @Test
    public void findByNameLikeTest() throws SQLException {
        productDa.save(product);
        createdIds.add(product.getId());
        List<Product> foundProducts = productDa.findByNameLike("Lap");
        assertFalse(foundProducts.isEmpty());
    }
}