package com.shop.management.controllers;

import java.sql.SQLException;

public interface DatabaseOperations {
    void connect() throws SQLException;
    void disconnect() throws SQLException;
    void createTables() throws SQLException;
}