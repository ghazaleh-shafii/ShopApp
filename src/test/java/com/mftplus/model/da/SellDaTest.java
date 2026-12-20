package com.mftplus.model.da;

import com.mftplus.model.entity.Sell;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SellDaTest {
    private final SellDa sellDa = new SellDa();
    private Sell sell;

    @BeforeEach
    public void init() {
        sell = Sell.builder()
                .customerId(1L)
                .productId(1L)
                .quantity(2)
                .totalPrice(90000.0)
                .sellDate(LocalDate.now())
                .build();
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
    }

    @Test
    public void findByCustomerIdTest() throws SQLException {
        sellDa.save(sell);
        List<Sell> list = sellDa.findByCustomerId(sell.getCustomerId());
        assertFalse(list.isEmpty());
    }
}