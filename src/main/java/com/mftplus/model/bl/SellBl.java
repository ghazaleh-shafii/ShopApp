package com.mftplus.model.bl;

import com.mftplus.model.da.CustomerDa;
import com.mftplus.model.da.ProductDa;
import com.mftplus.model.da.SellDa;
import com.mftplus.model.entity.Customer;
import com.mftplus.model.entity.Product;
import com.mftplus.model.entity.Sell;

import java.util.List;

public class SellBl {
    public void save(Sell sell) throws Exception {
        validateSell(sell);
        try (SellDa sellDa = new SellDa()) {
            sellDa.save(sell);
        }
    }

    public void update(Sell sell) throws Exception {
        if (sell == null || sell.getId() == null) {
            throw new IllegalArgumentException("Sell id is required");
        }
        validateSell(sell);
        try (SellDa sellDa = new SellDa()) {
            sellDa.update(sell);
        }
    }

    private void validateSell(Sell sell) throws Exception {
        if (sell == null) {
            throw new IllegalArgumentException("Sell is required");
        }
        if (sell.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer id is required");
        }
        if (sell.getProductId() == null) {
            throw new IllegalArgumentException("Product id is required");
        }
        if (sell.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        try (CustomerDa customerDa = new CustomerDa()) {
            Customer customer = customerDa.findById(sell.getCustomerId());
            if (customer == null) {
                throw new IllegalArgumentException("Customer not found");
            }
        }
        try (ProductDa productDa = new ProductDa()) {
            Product product = productDa.findById(sell.getProductId());
            if (product == null) {
                throw new IllegalArgumentException("Product not found");
            }
            if (sell.getTotalPrice() <= 0) {
                sell.setTotalPrice(product.getPrice() * sell.getQuantity());
            }
        }
    }

    public void deleteById(Long sellId) throws Exception {
        if (sellId == null) {
            throw new IllegalArgumentException("Sell id is required");
        }
        try (SellDa sellDa = new SellDa()) {
            sellDa.deleteById(sellId);
        }
    }

    public Sell findById(Long sellId) throws Exception {
        try (SellDa sellDa = new SellDa()) {
            return sellDa.findById(sellId);
        }
    }

    public List<Sell> findAll() throws Exception {
        try (SellDa sellDa = new SellDa()) {
            return sellDa.findAll();
        }
    }

    public List<Sell> findByCustomerId(Long customerId) throws Exception {
        try (SellDa sellDa = new SellDa()) {
            return sellDa.findByCustomerId(customerId);
        }
    }
}