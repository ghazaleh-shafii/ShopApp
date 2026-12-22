package com.mftplus.model.da;

import com.mftplus.model.entity.Customer;
import com.mftplus.model.utils.ConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDa implements AutoCloseable {
    private Connection connection;

    private Connection ensureConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = ConnectionProvider.getInstance().getConnection();
        }
        return connection;
    }

    public void save(Customer customer) throws SQLException {
        Connection conn = ensureConnection();

        try (PreparedStatement seqStmt = conn.prepareStatement("select customer_seq.nextval from dual");
             ResultSet resultSet = seqStmt.executeQuery()) {
            resultSet.next();
            customer.setId(resultSet.getLong(1));
        }

        String sql = "INSERT INTO CUSTOMERS (ID, NAME, FAMILY, PHONE, EMAIL) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customer.getId());
            ps.setString(2, customer.getName());
            ps.setString(3, customer.getFamily());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getEmail());
            ps.executeUpdate();
        }
    }

    public void update(Customer customer) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "UPDATE CUSTOMERS SET NAME=?, FAMILY=?, PHONE=?, EMAIL=? WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getFamily());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getEmail());
            ps.setLong(5, customer.getId());
            ps.executeUpdate();
        }
    }

    public void deleteById(Long customerId) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "DELETE FROM CUSTOMERS WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.executeUpdate();
        }
    }

    public Customer findById(Long customerId) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM CUSTOMERS WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet resultSet = ps.executeQuery()) {
                if (resultSet.next()) {
                    return Customer.builder()
                            .id(resultSet.getLong("ID"))
                            .name(resultSet.getString("NAME"))
                            .family(resultSet.getString("FAMILY"))
                            .phone(resultSet.getString("PHONE"))
                            .email(resultSet.getString("EMAIL"))
                            .build();
                }
                return null;
            }
        }
    }

    public List<Customer> findAll() throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM CUSTOMERS";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {
            List<Customer> customerList = new ArrayList<>();
            while (resultSet.next()) {
                customerList.add(Customer.builder()
                        .id(resultSet.getLong("ID"))
                        .name(resultSet.getString("NAME"))
                        .family(resultSet.getString("FAMILY"))
                        .phone(resultSet.getString("PHONE"))
                        .email(resultSet.getString("EMAIL"))
                        .build());
            }
            return customerList;
        }
    }

    public List<Customer> findByFamily(String family) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM CUSTOMERS WHERE FAMILY like ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, family + "%");
            try (ResultSet resultSet = ps.executeQuery()) {
                List<Customer> customerList = new ArrayList<>();
                while (resultSet.next()) {
                    customerList.add(Customer.builder()
                            .id(resultSet.getLong("ID"))
                            .name(resultSet.getString("NAME"))
                            .family(resultSet.getString("FAMILY"))
                            .phone(resultSet.getString("PHONE"))
                            .email(resultSet.getString("EMAIL"))
                            .build());
                }
                return customerList;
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