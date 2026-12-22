package com.mftplus.model.da;

import com.mftplus.model.entity.Sell;
import com.mftplus.model.utils.ConnectionProvider;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SellDa implements AutoCloseable {
    private Connection connection;

    private Connection ensureConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = ConnectionProvider.getInstance().getConnection();
        }
        return connection;
    }

    public void save(Sell sell) throws SQLException {
        Connection conn = ensureConnection();

        try (PreparedStatement seqStmt = conn.prepareStatement("select sell_seq.nextval from dual");
             ResultSet resultSet = seqStmt.executeQuery()) {
            resultSet.next();
            sell.setId(resultSet.getLong(1));
        }

        LocalDate sellDate = (sell.getSellDate() != null) ? sell.getSellDate() : LocalDate.now();
        String sql = "INSERT INTO SELLS (ID, CUSTOMER_ID, PRODUCT_ID, QUANTITY, TOTAL_PRICE, SELL_DATE) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sell.getId());
            ps.setLong(2, sell.getCustomerId());
            ps.setLong(3, sell.getProductId());
            ps.setInt(4, sell.getQuantity());
            ps.setDouble(5, sell.getTotalPrice());
            ps.setDate(6, Date.valueOf(sellDate));
            ps.executeUpdate();
        }
    }

    public void update(Sell sell) throws SQLException {
        Connection conn = ensureConnection();
        LocalDate sellDate = (sell.getSellDate() != null) ? sell.getSellDate() : LocalDate.now();
        String sql = "UPDATE SELLS SET CUSTOMER_ID=?, PRODUCT_ID=?, QUANTITY=?, TOTAL_PRICE=?, SELL_DATE=? WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sell.getCustomerId());
            ps.setLong(2, sell.getProductId());
            ps.setInt(3, sell.getQuantity());
            ps.setDouble(4, sell.getTotalPrice());
            ps.setDate(5, Date.valueOf(sellDate));
            ps.setLong(6, sell.getId());
            ps.executeUpdate();
        }
    }

    public void deleteById(Long sellId) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "DELETE FROM SELLS WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellId);
            ps.executeUpdate();
        }
    }

    public Sell findById(Long sellId) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM SELLS WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sellId);
            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    Date sqlDate = resultSet.getDate("SELL_DATE");
                    return Sell.builder()
                            .id(resultSet.getLong("ID"))
                            .customerId(resultSet.getLong("CUSTOMER_ID"))
                            .productId(resultSet.getLong("PRODUCT_ID"))
                            .quantity(resultSet.getInt("QUANTITY"))
                            .totalPrice(resultSet.getDouble("TOTAL_PRICE"))
                            .sellDate(sqlDate != null ? sqlDate.toLocalDate() : null)
                            .build();
                }
                return null;
            }
        }
    }

    public List<Sell> findAll() throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM SELLS";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {
            List<Sell> sellList = new ArrayList<>();
            while (resultSet.next()) {
                Date sqlDate = resultSet.getDate("SELL_DATE");
                sellList.add(Sell.builder()
                        .id(resultSet.getLong("ID"))
                        .customerId(resultSet.getLong("CUSTOMER_ID"))
                        .productId(resultSet.getLong("PRODUCT_ID"))
                        .quantity(resultSet.getInt("QUANTITY"))
                        .totalPrice(resultSet.getDouble("TOTAL_PRICE"))
                        .sellDate(sqlDate != null ? sqlDate.toLocalDate() : null)
                        .build());
            }
            return sellList;
        }
    }

    public List<Sell> findByCustomerId(Long customerId) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM SELLS WHERE CUSTOMER_ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet resultSet = ps.executeQuery()) {
                List<Sell> sellList = new ArrayList<>();
                while (resultSet.next()) {
                    Date sqlDate = resultSet.getDate("SELL_DATE");
                    sellList.add(Sell.builder()
                            .id(resultSet.getLong("ID"))
                            .customerId(resultSet.getLong("CUSTOMER_ID"))
                            .productId(resultSet.getLong("PRODUCT_ID"))
                            .quantity(resultSet.getInt("QUANTITY"))
                            .totalPrice(resultSet.getDouble("TOTAL_PRICE"))
                            .sellDate(sqlDate != null ? sqlDate.toLocalDate() : null)
                            .build());
                }
                return sellList;
            }
        }
    }

    @Override
    public void close() throws Exception {
        System.out.println("Close Connection");
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}