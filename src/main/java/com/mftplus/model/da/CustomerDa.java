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
    private PreparedStatement preparedStatement;

    public void save(Customer customer) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();

        try (PreparedStatement seqStmt = connection.prepareStatement("select customer_seq.nextval from dual");
             ResultSet resultSet = seqStmt.executeQuery()) {
            resultSet.next();
            customer.setId(resultSet.getLong(1));
        }

        preparedStatement = connection.prepareStatement(
                "INSERT INTO CUSTOMERS (ID, NAME, FAMILY, PHONE, EMAIL) VALUES (?, ?, ?, ?, ?)"
        );
        preparedStatement.setLong(1, customer.getId());
        preparedStatement.setString(2, customer.getName());
        preparedStatement.setString(3, customer.getFamily());
        preparedStatement.setString(4, customer.getPhone());
        preparedStatement.setString(5, customer.getEmail());
        preparedStatement.execute();
    }

    public void update(Customer customer) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "UPDATE CUSTOMERS SET NAME=?, FAMILY=?, PHONE=?, EMAIL=? WHERE ID=?"
        );
        preparedStatement.setString(1, customer.getName());
        preparedStatement.setString(2, customer.getFamily());
        preparedStatement.setString(3, customer.getPhone());
        preparedStatement.setString(4, customer.getEmail());
        preparedStatement.setLong(5, customer.getId());
        preparedStatement.execute();
    }

    public void deleteById(Long customerId) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "DELETE FROM CUSTOMERS WHERE ID=?"
        );
        preparedStatement.setLong(1, customerId);
        preparedStatement.execute();
    }

    public Customer findById(Long customerId) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM CUSTOMERS WHERE ID=?"
        );
        preparedStatement.setLong(1, customerId);
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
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

    public List<Customer> findAll() throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement("SELECT * FROM CUSTOMERS");
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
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
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM CUSTOMERS WHERE FAMILY like ?"
        );
        preparedStatement.setString(1, family + "%");
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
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