package com.mftplus.model.bl;

import com.mftplus.model.da.ProductDa;
import com.mftplus.model.entity.Product;

import java.util.List;

public class ProductBl {
    public void save(Product product) throws Exception {
        validate(product);
        try (ProductDa productDa = new ProductDa()) {
            productDa.save(product);
        }
    }

    public void update(Product product) throws Exception {
        if (product == null || product.getId() == null) {
            throw new IllegalArgumentException("Product id is required");
        }
        validate(product);
        try (ProductDa productDa = new ProductDa()) {
            productDa.update(product);
        }
    }

    public void deleteById(Long productId) throws Exception {
        if (productId == null) {
            throw new IllegalArgumentException("Product id is required");
        }
        try (ProductDa productDa = new ProductDa()) {
            productDa.deleteById(productId);
        }
    }

    public Product findById(Long productId) throws Exception {
        try (ProductDa productDa = new ProductDa()) {
            return productDa.findById(productId);
        }
    }

    public List<Product> findAll() throws Exception {
        try (ProductDa productDa = new ProductDa()) {
            return productDa.findAll();
        }
    }

    public List<Product> findByNameLike(String name) throws Exception {
        try (ProductDa productDa = new ProductDa()) {
            return productDa.findByNameLike(name == null ? "" : name.trim());
        }
    }

    private void validate(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product is required");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Price must be >= 0");
        }
    }
}