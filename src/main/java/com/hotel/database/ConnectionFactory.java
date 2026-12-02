package com.hotel.database;

import com.hotel.config.DatabaseConfig;
import com.hotel.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private ConnectionFactory () {}

    public static Connection getConnection () {
        try {
            return DriverManager.getConnection(DatabaseConfig.getUrl(), DatabaseConfig.getUsername(), DatabaseConfig.getPassword());
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to the database.", e);
        }
    }
}