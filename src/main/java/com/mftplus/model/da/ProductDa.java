package com.mftplus.model.da;

import com.mftplus.model.entity.Product;
import com.mftplus.model.utils.ConnectionProvider;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDa implements AutoCloseable {
    private ConnectionProvider connectionProvider = new ConnectionProvider();
    private Connection connection;
    private PreparedStatement preparedStatement;

    public void save(Product product) throws SQLException {
        connection = connectionProvider.getConnection();
        preparedStatement = connection.prepareStatement(
                "select product_seq.nextval from dual"
        );
        ResultSet resultSet = preparedStatement.executeQuery();
        resultSet.next();
        product.setId(resultSet.getLong("nextval"));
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
        connection = connectionProvider.getConnection();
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
        connection = connectionProvider.getConnection();
        preparedStatement = connection.prepareStatement(
                "DELETE FROM PRODUCTS WHERE ID=?"
        );
        preparedStatement.setLong(1, productId);
        preparedStatement.execute();
    }

    public Product findById(Long productId) throws SQLException {
        connection = connectionProvider.getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM PRODUCTS WHERE ID=?"
        );
        preparedStatement.setLong(1, productId);
        ResultSet resultSet = preparedStatement.executeQuery();
        Product product = null;
        if (resultSet.next()) {
            product = Product
                    .builder()
                    .id(resultSet.getLong("ID"))
                    .name(resultSet.getString("NAME"))
                    .brand(resultSet.getString("BRAND"))
                    .price(resultSet.getDouble("PRICE"))
                    .build();
        }
        return product;
    }

    public List<Product> findAll() throws SQLException {
        connection = connectionProvider.getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM PRODUCTS"
        );
        ResultSet resultSet = preparedStatement.executeQuery();

        List<Product> productList = new ArrayList<>();
        while (resultSet.next()) {
            Product product = Product
                    .builder()
                    .id(resultSet.getLong("ID"))
                    .name(resultSet.getString("NAME"))
                    .brand(resultSet.getString("BRAND"))
                    .price(resultSet.getDouble("PRICE"))
                    .build();
            productList.add(product);
        }
        return productList;
    }

    // Custom finder
    public List<Product> findByNameLike(String name) throws SQLException {
        connection = connectionProvider.getConnection();
        preparedStatement = connection.prepareStatement(
                "SELECT * FROM PRODUCTS WHERE NAME like ?"
        );
        preparedStatement.setString(1, name + "%");
        ResultSet resultSet = preparedStatement.executeQuery();

        List<Product> productList = new ArrayList<>();
        while (resultSet.next()) {
            Product product = Product
                    .builder()
                    .id(resultSet.getLong("ID"))
                    .name(resultSet.getString("NAME"))
                    .brand(resultSet.getString("BRAND"))
                    .price(resultSet.getDouble("PRICE"))
                    .build();
            productList.add(product);
        }
        return productList;
    }

    @Override
    public void close() throws Exception {
        System.out.println("close connection");
        if (preparedStatement != null) {
            preparedStatement.close();
        }
        if (connection != null) {
            connection.close();
        }
    }
}