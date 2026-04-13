package com.shop.management.database;

import com.shop.management.models.Product;
import com.shop.management.models.ShopInfo;
import com.shop.management.models.User;


import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBHelper {
    public static Connection connect() {
    try {
        String url = "jdbc:mysql://localhost:3306/shop_management";
        String user = "root";
        String pass = "india123";  // ← ENTER YOUR PASSWORD

        return DriverManager.getConnection(url, user, pass);

    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}


public static List<Map<String, Object>> getDailySales(String date) {
    List<Map<String, Object>> list = new ArrayList<>();

    String sql =
    "SELECT s.sale_id, s.date, s.total, s.customer_name, " +
    "p.name AS product_name, si.quantity, si.price " +
    "FROM sales s " +
    "JOIN sale_items si ON s.sale_id = si.sale_id " +
    "JOIN products p ON si.product_id = p.id " +
    "WHERE DATE(s.date) = ? " +
    "ORDER BY s.sale_id ASC";


    try (Connection conn = connect();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, date);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Map<String, Object> row = new HashMap<>();

            row.put("sale_id", rs.getInt("sale_id"));
            row.put("date", rs.getString("date"));
            row.put("total", rs.getDouble("total"));
            row.put("quantity", rs.getInt("quantity"));
            row.put("price", rs.getDouble("price"));
            row.put("product_name", rs.getString("product_name"));
            row.put("customer", rs.getString("customer_name")); // from your invoice

            list.add(row);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
    return list;
}




    




    private static final String URL =
            "jdbc:mysql://localhost:3306/shop_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "india123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // =====================================================
    // INIT DB (ALL TABLES + default admin + default shop_info)
    // =====================================================
    public static void initDB() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {

            // USERS TABLE
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "password VARCHAR(255) NOT NULL," +
                    "role ENUM('ADMIN','USER') NOT NULL)");

            // PRODUCTS TABLE
            st.executeUpdate("CREATE TABLE IF NOT EXISTS products (" +
                    "id INT PRIMARY KEY," +
                    "name VARCHAR(100) NOT NULL," +
                    "category VARCHAR(50) NOT NULL DEFAULT 'General'," +
                    "price DOUBLE NOT NULL," +
                    "quantity INT NOT NULL," +
                    "reorder_level INT NOT NULL DEFAULT 5)");

            // SALES TABLE
            st.executeUpdate("CREATE TABLE IF NOT EXISTS sales (" +
                    "sale_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "total DOUBLE NOT NULL)");

            // SALE ITEMS TABLE
            st.executeUpdate("CREATE TABLE IF NOT EXISTS sale_items (" +
                    "item_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "sale_id INT NOT NULL," +
                    "product_id INT NOT NULL," +
                    "quantity INT NOT NULL," +
                    "price DOUBLE NOT NULL," +
                    "FOREIGN KEY (sale_id) REFERENCES sales(sale_id) ON DELETE CASCADE," +
                    "FOREIGN KEY (product_id) REFERENCES products(id))");

            // ⭐ SHOP INFO TABLE
            st.executeUpdate("CREATE TABLE IF NOT EXISTS shop_info (" +
                    "id INT PRIMARY KEY DEFAULT 1," +
                    "shop_name VARCHAR(200)," +
                    "address TEXT," +
                    "phone VARCHAR(50)," +
                    "footer TEXT)");

            // ⭐ Insert empty shop_info if missing
            PreparedStatement psi = conn.prepareStatement(
                    "INSERT INTO shop_info (id, shop_name, address, phone, footer) " +
                            "SELECT 1, '', '', '', '' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_info WHERE id=1)");
            psi.executeUpdate();
            psi.close();

            // ⭐ Insert default admin if not exists
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (username, password, role) " +
                            "SELECT ?, ?, ? FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = ?)");
            ps.setString(1, "admin");
            ps.setString(2, "admin");
            ps.setString(3, "ADMIN");
            ps.setString(4, "admin");
            ps.executeUpdate();
            ps.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ======================================================
    // SHOP INFO GET + UPDATE
    // ======================================================
    public static ShopInfo getShopInfo() {
        String sql = "SELECT shop_name, address, phone, footer FROM shop_info WHERE id = 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new ShopInfo(
                        rs.getString("shop_name"),
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("footer")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ShopInfo("", "", "", "");
    }

    public static void updateShopInfo(ShopInfo info) {
        String sql = "INSERT INTO shop_info (id, shop_name, address, phone, footer) " +
                "VALUES (1, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE shop_name=VALUES(shop_name), address=VALUES(address), phone=VALUES(phone), footer=VALUES(footer)";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, info.getShopName());
            ps.setString(2, info.getAddress());
            ps.setString(3, info.getPhone());
            ps.setString(4, info.getFooter());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ======================================================
    // PRODUCT GAP ID LOGIC + FIX IDs
    // ======================================================
    public static int getNextAvailableId() {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM products ORDER BY id";

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) ids.add(rs.getInt("id"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (ids.isEmpty()) return 1;

        for (int i = 1; i <= ids.size(); i++)
            if (!ids.contains(i)) return i;

        return ids.size() + 1;
    }

    public static void fixProductIds() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("SET @count = 0");
            st.execute("UPDATE products SET id = (@count:=@count+1) ORDER BY id");
            st.execute("ALTER TABLE products AUTO_INCREMENT = 1");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ======================================================
    // PRODUCTS CRUD
    // ======================================================
    public static void insertProduct(Product p) {
        String sql = "INSERT INTO products (id, name, category, price, quantity, reorder_level) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            int id = getNextAvailableId();
            ps.setInt(1, id);
            ps.setString(2, p.getName());
            ps.setString(3, p.getCategory());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getQuantity());
            ps.setInt(6, p.getReorderLevel());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getInt("reorder_level")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static void updateProduct(Product p) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE products SET name=?, category=?, price=?, quantity=?, reorder_level=? WHERE id=?")) {

            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getQuantity());
            ps.setInt(5, p.getReorderLevel());
            ps.setInt(6, p.getProductId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void deleteProduct(int id) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            fixProductIds();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ======================================================
    // USERS
    // ======================================================
    public static String authenticateUser(String username, String password) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT role FROM users WHERE username=? AND password=?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("role");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public static void insertUser(String username, String password, String role) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO users(username,password,role) VALUES(?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void deleteUser(int id) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    // ======================================================
// USERS EXTRA FUNCTIONS (for Manage Users Panel)
// ======================================================

// Fetch all users
public static List<User> getAllUsers() {
    List<User> list = new ArrayList<>();
    String sql = "SELECT id, username, role FROM users ORDER BY id";

    try (Connection conn = getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            list.add(new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("role")
            ));
        }

    } catch (SQLException e) { e.printStackTrace(); }

    return list;
}

// Check if username exists
public static boolean userExists(String username) {
    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(
             "SELECT 1 FROM users WHERE username=?")) {

        ps.setString(1, username);
        ResultSet rs = ps.executeQuery();
        return rs.next(); // true = exists

    } catch (SQLException e) { e.printStackTrace(); }
    return false;
}

// Update user (role & password)
public static void updateUser(int id, String username, String password, String role) {
    String sql = "UPDATE users SET username=?, password=?, role=? WHERE id=?";
    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, username);
        ps.setString(2, password);
        ps.setString(3, role);
        ps.setInt(4, id);
        ps.executeUpdate();

    } catch (SQLException e) {
        e.printStackTrace();
    }
}


    // ======================================================
    // SALES
    // ======================================================
   public static int insertSale(double total, String customerName) {
    String sql = "INSERT INTO sales(total, customer_name) VALUES(?, ?)";

    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setDouble(1, total);
        ps.setString(2, customerName);
        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) return rs.getInt(1);

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return -1;
}
public static void fixUserIds() {
    try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
        st.execute("SET @count = 0");
        st.execute("UPDATE users SET id = (@count:=@count+1) ORDER BY id");
        st.execute("ALTER TABLE users AUTO_INCREMENT = 1");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}






    public static void insertSaleItem(int saleId, int productId, int qty, double price) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO sale_items(sale_id,product_id,quantity,price) VALUES(?,?,?,?)")) {
            ps.setInt(1, saleId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            ps.setDouble(4, price);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void reduceStock(int id, int qty) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE products SET quantity = quantity - ? WHERE id=?")) {
            ps.setInt(1, qty);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
