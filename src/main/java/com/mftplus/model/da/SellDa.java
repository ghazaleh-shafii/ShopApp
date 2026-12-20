package com.mftplus.model.da;

import com.mftplus.model.entity.Sell;
import com.mftplus.model.utils.ConnectionProvider;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SellDa implements AutoCloseable {
    private Connection connection;
    private PreparedStatement preparedStatement;

    public void save(Sell sell) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();

        try (PreparedStatement seqStmt = connection.prepareStatement("select sell_seq.nextval from dual");
             ResultSet resultSet = seqStmt.executeQuery()) {
            resultSet.next();
            sell.setId(resultSet.getLong(1));
        }

        LocalDate sellDate = (sell.getSellDate() != null) ? sell.getSellDate() : LocalDate.now();
        preparedStatement = connection.prepareStatement(
                "INSERT INTO SELLS (ID, CUSTOMER_ID, PRODUCT_ID, QUANTITY, TOTAL_PRICE, SELL_DATE) VALUES (?, ?, ?, ?, ?, ?)"
        );
        preparedStatement.setLong(1, sell.getId());
        preparedStatement.setLong(2, sell.getCustomerId());
        preparedStatement.setLong(3, sell.getProductId());
        preparedStatement.setInt(4, sell.getQuantity());
        preparedStatement.setDouble(5, sell.getTotalPrice());
        preparedStatement.setDate(6, Date.valueOf(sellDate));
        preparedStatement.execute();
    }

    public void update(Sell sell) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        LocalDate sellDate = (sell.getSellDate() != null) ? sell.getSellDate() : LocalDate.now();
        preparedStatement = connection.prepareStatement(
                "UPDATE SELLS SET CUSTOMER_ID=?, PRODUCT_ID=?, QUANTITY=?, TOTAL_PRICE=?, SELL_DATE=? WHERE ID=?"
        );
        preparedStatement.setLong(1, sell.getCustomerId());
        preparedStatement.setLong(2, sell.getProductId());
        preparedStatement.setInt(3, sell.getQuantity());
        preparedStatement.setDouble(4, sell.getTotalPrice());
        preparedStatement.setDate(5, Date.valueOf(sellDate));
        preparedStatement.setLong(6, sell.getId());
        preparedStatement.execute();
    }

    public void deleteById(Long sellId) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "DELETE FROM SELLS WHERE ID=?"
        );
        preparedStatement.setLong(1, sellId);
        preparedStatement.execute();
    }

    public Sell findById(Long sellId) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM SELLS WHERE ID=?"
        );
        preparedStatement.setLong(1, sellId);
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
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

    public List<Sell> findAll() throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement("SELECT * FROM SELLS");
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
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
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM SELLS WHERE CUSTOMER_ID=?"
        );
        preparedStatement.setLong(1, customerId);
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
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

    @Override
    public void close() throws Exception {
        System.out.println("Close Connection");
        if (preparedStatement != null) {
            preparedStatement.close();
        }
        if (connection != null) {
            connection.close();
        }
    }
}