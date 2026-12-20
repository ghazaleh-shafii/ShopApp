package com.mftplus.model.utils;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionProvider {
    private final static BasicDataSource BASIC_DATA_SOURCE = new BasicDataSource();
    private final static ConnectionProvider CONNECTION_PROVIDER = new ConnectionProvider();

    private ConnectionProvider() {
    }

    public static ConnectionProvider getInstance() {
        return CONNECTION_PROVIDER;
    }

    static {
        BASIC_DATA_SOURCE.setDriverClassName("oracle.jdbc.OracleDriver");
        BASIC_DATA_SOURCE.setUrl("jdbc:oracle:thin:@localhost:1521:xe");
        BASIC_DATA_SOURCE.setUsername("java");
        BASIC_DATA_SOURCE.setPassword("java123");
        BASIC_DATA_SOURCE.setMinIdle(5);
        BASIC_DATA_SOURCE.setMaxTotal(20);
    }

    public Connection getConnection() throws SQLException {
        System.out.println("Get New Connection");
        return BASIC_DATA_SOURCE.getConnection();
    }
}