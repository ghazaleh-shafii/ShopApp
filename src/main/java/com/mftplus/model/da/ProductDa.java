package com.mftplus.model.da;

import com.mftplus.model.entity.Product;
import com.mftplus.model.utils.ConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDa implements AutoCloseable {
    private Connection connection;
    private PreparedStatement preparedStatement;

    public void save(Product product) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();

        try (PreparedStatement seqStmt = connection.prepareStatement("select product_seq.nextval from dual");
             ResultSet resultSet = seqStmt.executeQuery()) {
            resultSet.next();
            product.setId(resultSet.getLong(1));
        }

        preparedStatement = connection.prepareStatement(
                "INSERT INTO PRODUCTS(ID, NAME, BRAND, PRICE) VALUES(?,?,?,?)"
        );
        preparedStatement.setLong(1, product.getId());
        preparedStatement.setString(2, product.getName());
        preparedStatement.setString(3, product.getBrand());
        preparedStatement.setDouble(4, product.getPrice());
        preparedStatement.execute();
    }

    public void update(Product product) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "UPDATE PRODUCTS SET NAME=?, BRAND=?, PRICE=? WHERE ID=?"
        );
        preparedStatement.setString(1, product.getName());
        preparedStatement.setString(2, product.getBrand());
        preparedStatement.setDouble(3, product.getPrice());
        preparedStatement.setLong(4, product.getId());
        preparedStatement.execute();
    }

    public void deleteById(Long productId) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "DELETE FROM PRODUCTS WHERE ID=?"
        );
        preparedStatement.setLong(1, productId);
        preparedStatement.execute();
    }

    public Product findById(Long productId) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM PRODUCTS WHERE ID=?"
        );
        preparedStatement.setLong(1, productId);
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                return Product.builder()
                        .id(resultSet.getLong("ID"))
                        .name(resultSet.getString("NAME"))
                        .brand(resultSet.getString("BRAND"))
                        .price(resultSet.getDouble("PRICE"))
                        .build();
            }
            return null;
        }
    }

    public List<Product> findAll() throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement("SELECT * FROM PRODUCTS");
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
            List<Product> productList = new ArrayList<>();
            while (resultSet.next()) {
                productList.add(Product.builder()
                        .id(resultSet.getLong("ID"))
                        .name(resultSet.getString("NAME"))
                        .brand(resultSet.getString("BRAND"))
                        .price(resultSet.getDouble("PRICE"))
                        .build());
            }
            return productList;
        }
    }

    public List<Product> findByNameLike(String name) throws SQLException {
        connection = ConnectionProvider.getInstance().getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM PRODUCTS WHERE NAME like ?"
        );
        preparedStatement.setString(1, name + "%");
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
            List<Product> productList = new ArrayList<>();
            while (resultSet.next()) {
                productList.add(Product.builder()
                        .id(resultSet.getLong("ID"))
                        .name(resultSet.getString("NAME"))
                        .brand(resultSet.getString("BRAND"))
                        .price(resultSet.getDouble("PRICE"))
                        .build());
            }
            return productList;
        }
    }

    @Override
    public void close() throws Exception {
        System.out.println("Close connection");
        if (preparedStatement != null) {
            preparedStatement.close();
        }
        if (connection != null) {
            connection.close();
        }
    }
}