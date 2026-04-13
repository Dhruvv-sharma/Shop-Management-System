package com.shop.management.controllers;

import com.shop.management.models.Product;
import com.shop.management.models.Sale;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager implements DatabaseOperations {
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:shop_management.db";

    @Override
    public void connect() throws SQLException {
        connection = DriverManager.getConnection(DB_URL);
    }

    @Override
    public void disconnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Override
    public void createTables() throws SQLException {
        String productsTable = """
            CREATE TABLE IF NOT EXISTS products (
                product_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                price REAL NOT NULL,
                quantity INTEGER NOT NULL,
                reorder_level INTEGER NOT NULL
            )
        """;

        String salesTable = """
            CREATE TABLE IF NOT EXISTS sales (
                transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL,
                total_amount REAL NOT NULL,
                products_sold TEXT NOT NULL
            )
        """;

        String stockHistoryTable = """
            CREATE TABLE IF NOT EXISTS stock_history (
                history_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER,
                change_type TEXT,
                quantity_change INTEGER,
                date TEXT,
                FOREIGN KEY(product_id) REFERENCES products(product_id)
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(productsTable);
            stmt.execute(salesTable);
            stmt.execute(stockHistoryTable);
        }
    }

    public void addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, category, price, quantity, reorder_level) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getCategory());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setInt(5, product.getReorderLevel());
            pstmt.executeUpdate();
        }
    }

    public void updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET name=?, category=?, price=?, quantity=?, reorder_level=? WHERE product_id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getCategory());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setInt(5, product.getReorderLevel());
            pstmt.setInt(6, product.getProductId());
            pstmt.executeUpdate();
        }
    }

    public void deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.executeUpdate();
        }
    }

    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("reorder_level")
                ));
            }
        }
        return products;
    }

    public Product getProductById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE product_id=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("reorder_level")
                );
            }
        }
        return null;
    }

    public void addSale(Sale sale) throws SQLException {
        String sql = "INSERT INTO sales (date, total_amount, products_sold) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, sale.getDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            pstmt.setDouble(2, sale.getTotalAmount());
            pstmt.setString(3, sale.getProductsSold());
            pstmt.executeUpdate();
        }
    }

    public List<Sale> getSalesByDateRange(LocalDateTime start, LocalDateTime end) throws SQLException {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE date BETWEEN ? AND ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, start.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            pstmt.setString(2, end.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                sales.add(new Sale(
                    rs.getInt("transaction_id"),
                    LocalDateTime.parse(rs.getString("date"), DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    rs.getDouble("total_amount"),
                    rs.getString("products_sold")
                ));
            }
        }
        return sales;
    }

    public List<Product> getLowStockProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE quantity <= reorder_level";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("reorder_level")
                ));
            }
        }
        return products;
    }

    public double getTodaySales() throws SQLException {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        String sql = "SELECT SUM(total_amount) as total FROM sales WHERE date >= ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, today.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }
        return 0.0;
    }
}