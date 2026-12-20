package com.mftplus.model.da;

import com.mftplus.model.entity.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProductDaTest {
    private final ProductDa productDa = new ProductDa();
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
        productDa.close();
    }

    @Test
    public void saveTest() throws SQLException {
        productDa.save(product);
        Product foundProduct = productDa.findById(product.getId());
        assertEquals(product.getId(), foundProduct.getId());
        assertEquals(product.getName(), foundProduct.getName());
        assertEquals(product.getBrand(), foundProduct.getBrand());
        assertEquals(product.getPrice(), foundProduct.getPrice());
    }

    @Test
    public void updateTest() throws SQLException {
        productDa.save(product);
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
        Product foundProduct = productDa.findById(product.getId());
        assertEquals(product.getId(), foundProduct.getId());
        assertEquals(product.getName(), foundProduct.getName());
        assertEquals(product.getBrand(), foundProduct.getBrand());
        assertEquals(product.getPrice(), foundProduct.getPrice());
    }

    @Test
    public void findAllTest() throws SQLException {
        productDa.save(product);
        productDa.save(product);
        productDa.save(product);
        List<Product> foundProducts = productDa.findAll();
        assertTrue(foundProducts.size() >= 3);
    }

    @Test
    public void findByNameLikeTest() throws SQLException {
        productDa.save(product);
        List<Product> foundProducts = productDa.findByNameLike("Lap");
        assertFalse(foundProducts.isEmpty());
    }
}