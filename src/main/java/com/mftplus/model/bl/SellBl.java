package com.mftplus.model.bl;

import com.mftplus.model.da.SellDa;
import com.mftplus.model.entity.Sell;

import java.util.List;

public class SellBl {
    public void save(Sell sell) throws Exception {
        try (SellDa sellDa = new SellDa()) {
            sellDa.save(sell);
        }
    }

    public void update(Sell sell) throws Exception {
        try (SellDa sellDa = new SellDa()) {
            sellDa.update(sell);
        }
    }

    public void deleteById(Long sellId) throws Exception {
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