package com.mftplus.model.bl;

import com.mftplus.model.da.ProductDa;
import com.mftplus.model.entity.Product;

import java.util.List;

public class ProductBl {
    public void save(Product product) throws Exception {
        try (ProductDa productDa = new ProductDa()) {
            // Business Logic
            productDa.save(product);
        }
    }

    public void update(Product product) throws Exception {
        try (ProductDa productDa = new ProductDa()) {
            productDa.update(product);
        }
    }

    public void deleteById(Long productId) throws Exception {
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
            return productDa.findByNameLike(name);
        }
    }
}