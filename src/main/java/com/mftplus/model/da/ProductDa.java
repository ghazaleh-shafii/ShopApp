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

    private Connection ensureConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = ConnectionProvider.getInstance().getConnection();
        }
        return connection;
    }

    public void save(Product product) throws SQLException {
        Connection conn = ensureConnection();

        try (PreparedStatement seqStmt = conn.prepareStatement("select product_seq.nextval from dual");
             ResultSet resultSet = seqStmt.executeQuery()) {
            resultSet.next();
            product.setId(resultSet.getLong(1));
        }

        String sql = "INSERT INTO PRODUCTS(ID, NAME, BRAND, PRICE) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, product.getId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getBrand());
            ps.setDouble(4, product.getPrice());
            ps.executeUpdate();
        }
    }

    public void update(Product product) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "UPDATE PRODUCTS SET NAME=?, BRAND=?, PRICE=? WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getBrand());
            ps.setDouble(3, product.getPrice());
            ps.setLong(4, product.getId());
            ps.executeUpdate();
        }
    }

    public void deleteById(Long productId) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "DELETE FROM PRODUCTS WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ps.executeUpdate();
        }
    }

    public Product findById(Long productId) throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM PRODUCTS WHERE ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet resultSet = ps.executeQuery()) {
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
    }

    public List<Product> findAll() throws SQLException {
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM PRODUCTS";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {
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
        Connection conn = ensureConnection();
        String sql = "SELECT * FROM PRODUCTS WHERE NAME like ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name + "%");
            try (ResultSet resultSet = ps.executeQuery()) {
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
    }

    @Override
    public void close() throws Exception {
        System.out.println("Close connection");
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}