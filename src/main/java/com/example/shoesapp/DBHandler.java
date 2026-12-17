package com.example.shoesapp;

import com.example.shoesapp.Model.Category;
import com.example.shoesapp.Model.Order;
import com.example.shoesapp.Model.OrderItem;
import com.example.shoesapp.Model.Product;
import com.example.shoesapp.Model.SizeOption;
import com.example.shoesapp.Model.User;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DBHandler {

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/Demo";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "2779";

    public DBHandler() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC driver not found.", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public User authenticate(String login) throws SQLException {
        String sql = "SELECT u.user_id, u.last_name, u.first_name, u.middle_name, u.login, r.role_name "
                + "FROM users u "
                + "JOIN roles r ON u.role_id = r.role_id "
                + "WHERE u.login = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("last_name"),
                            rs.getString("first_name"),
                            rs.getString("middle_name"),
                            rs.getString("login"),
                            rs.getString("role_name")
                    );
                }
            }
        }
        return null;
    }

    public List<User> getUsers() throws SQLException {
        String sql = "SELECT u.user_id, u.last_name, u.first_name, u.middle_name, u.login, r.role_name "
                + "FROM users u JOIN roles r ON u.role_id = r.role_id "
                + "ORDER BY u.last_name, u.first_name, u.middle_name";
        List<User> users = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("last_name"),
                        rs.getString("first_name"),
                        rs.getString("middle_name"),
                        rs.getString("login"),
                        rs.getString("role_name")));
            }
        }
        return users;
    }

    public List<Category> getCategories() throws SQLException {
        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name";
        List<Category> categories = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                categories.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name")));
            }
        }
        return categories;
    }

    public List<Product> getProducts() throws SQLException {
        // скидка
        String sql = "SELECT p.product_id, p.product_name, p.description, p.composition, p.image_name, p.price, "
                + "c.category_id, c.category_name, sc.subcategory_name, m.manufacturer_name, "
                + "COALESCE(SUM(si.quantity), 0) AS total_quantity, "
                + "CASE WHEN EXISTS ("
                + "  SELECT 1 "
                + "  FROM order_items oi "
                + "  JOIN orders o ON o.order_id = oi.order_id "
                + "  JOIN stock_items si2 ON si2.stock_item_id = oi.stock_item_id "
                + "  WHERE si2.product_id = p.product_id "
                + "    AND date_trunc('month', o.order_date) = date_trunc('month', CURRENT_DATE - INTERVAL '1 month')"
                + ") THEN FALSE ELSE TRUE END AS discounted "
                + "FROM products p "
                + "JOIN subcategories sc ON p.subcategory_id = sc.subcategory_id "
                + "JOIN categories c ON sc.category_id = c.category_id "
                + "JOIN manufacturers m ON p.manufacturer_id = m.manufacturer_id "
                + "LEFT JOIN stock_items si ON si.product_id = p.product_id "
                + "GROUP BY p.product_id, p.product_name, p.description, p.composition, p.image_name, p.price, "
                + "c.category_id, c.category_name, sc.subcategory_name, m.manufacturer_name "
                + "ORDER BY p.product_name";

        List<Product> products = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("description"),
                        rs.getString("composition"),
                        rs.getString("image_name"),
                        rs.getDouble("price"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("subcategory_name"),
                        rs.getString("manufacturer_name"),
                        rs.getInt("total_quantity"),
                        rs.getBoolean("discounted")));
            }
        }
        return products;
    }

    public List<SizeOption> getSizes(int productId) throws SQLException {
        String sql = "SELECT si.stock_item_id, s.size_value, si.quantity "
                + "FROM stock_items si "
                + "JOIN sizes s ON si.size_id = s.size_id "
                + "WHERE si.product_id = ? "
                + "ORDER BY s.size_value";
        List<SizeOption> sizes = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sizes.add(new SizeOption(
                            rs.getInt("stock_item_id"),
                            rs.getDouble("size_value"),
                            rs.getInt("quantity")));
                }
            }
        }
        return sizes;
    }

    public List<Order> getOrders(User currentUser) throws SQLException {
        boolean managerOrAdmin = currentUser != null && currentUser.isManagerOrAdmin();
        String sql = "SELECT o.order_id, o.user_id, "
                + "trim(concat(u.last_name, ' ', u.first_name, ' ', coalesce(u.middle_name, ''))) AS client_name, "
                + "o.order_date, "
                + "COALESCE(COUNT(oi.order_item_id), 0) AS items_count, "
                + "COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS total "
                + "FROM orders o "
                + "JOIN users u ON u.user_id = o.user_id "
                + "LEFT JOIN order_items oi ON oi.order_id = o.order_id ";
        if (!managerOrAdmin) {
            sql += "WHERE o.user_id = ? ";
        }
        sql += "GROUP BY o.order_id, o.user_id, client_name, o.order_date "
                + "ORDER BY o.order_date DESC, o.order_id DESC";

        List<Order> orders = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!managerOrAdmin) {
                ps.setInt(1, currentUser == null ? -1 : currentUser.getUserId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(new Order(
                            rs.getInt("order_id"),
                            rs.getInt("user_id"),
                            rs.getString("client_name"),
                            rs.getDate("order_date").toLocalDate(),
                            rs.getInt("items_count"),
                            rs.getDouble("total")));
                }
            }
        }
        return orders;
    }

    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        String sql = "SELECT oi.order_item_id, oi.stock_item_id, p.product_name, m.manufacturer_name, "
                + "s.size_value, oi.quantity, oi.unit_price "
                + "FROM order_items oi "
                + "JOIN stock_items si ON si.stock_item_id = oi.stock_item_id "
                + "JOIN products p ON p.product_id = si.product_id "
                + "JOIN manufacturers m ON m.manufacturer_id = p.manufacturer_id "
                + "JOIN sizes s ON s.size_id = si.size_id "
                + "WHERE oi.order_id = ? "
                + "ORDER BY p.product_name, s.size_value";
        List<OrderItem> items = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                            rs.getInt("order_item_id"),
                            rs.getInt("stock_item_id"),
                            rs.getString("product_name"),
                            rs.getString("manufacturer_name"),
                            rs.getDouble("size_value"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price")));
                }
            }
        }
        return items;
    }

    private int nextId(Connection conn, String table, String idColumn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(" + idColumn + "), 0) + 1 FROM " + table;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int createOrder(int userId, List<OrderItem> items) throws SQLException {
        String insertOrder = "INSERT INTO orders (order_id, user_id, order_date) VALUES (?, ?, ?)";
        String insertItem = "INSERT INTO order_items (order_item_id, order_id, stock_item_id, quantity, unit_price) VALUES (?, ?, ?, ?, ?)";
        String updateStock = "UPDATE stock_items SET quantity = quantity - ? WHERE stock_item_id = ? AND quantity >= ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                // В таблицах нет автоинкремента, поэтому ID выдаём вручную.
                int orderId = nextId(conn, "orders", "order_id");
                try (PreparedStatement ps = conn.prepareStatement(insertOrder)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);
                    ps.setDate(3, Date.valueOf(LocalDate.now()));
                    ps.executeUpdate();
                }

                for (OrderItem item : items) {
                    try (PreparedStatement psStock = conn.prepareStatement(updateStock)) {
                        psStock.setInt(1, item.getQuantity());
                        psStock.setInt(2, item.getStockItemId());
                        psStock.setInt(3, item.getQuantity());
                        int updated = psStock.executeUpdate();
                        if (updated != 1) {
                            throw new SQLException("Недостаточно товара на складе для позиции: " + item.getPositionLabel());
                        }
                    }
                    int orderItemId = nextId(conn, "order_items", "order_item_id");
                    try (PreparedStatement psItem = conn.prepareStatement(insertItem)) {
                        psItem.setInt(1, orderItemId);
                        psItem.setInt(2, orderId);
                        psItem.setInt(3, item.getStockItemId());
                        psItem.setInt(4, item.getQuantity());
                        psItem.setBigDecimal(5, BigDecimal.valueOf(item.getUnitPrice()));
                        psItem.executeUpdate();
                    }
                }

                conn.commit();
                return orderId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void addOrderItem(int orderId, OrderItem item) throws SQLException {
        String insertItem = "INSERT INTO order_items (order_item_id, order_id, stock_item_id, quantity, unit_price) VALUES (?, ?, ?, ?, ?)";
        String updateStock = "UPDATE stock_items SET quantity = quantity - ? WHERE stock_item_id = ? AND quantity >= ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psStock = conn.prepareStatement(updateStock)) {
                    psStock.setInt(1, item.getQuantity());
                    psStock.setInt(2, item.getStockItemId());
                    psStock.setInt(3, item.getQuantity());
                    int updated = psStock.executeUpdate();
                    if (updated != 1) {
                        throw new SQLException("Недостаточно товара на складе для позиции: " + item.getPositionLabel());
                    }
                }
                int orderItemId = nextId(conn, "order_items", "order_item_id");
                try (PreparedStatement psItem = conn.prepareStatement(insertItem)) {
                    psItem.setInt(1, orderItemId);
                    psItem.setInt(2, orderId);
                    psItem.setInt(3, item.getStockItemId());
                    psItem.setInt(4, item.getQuantity());
                    psItem.setBigDecimal(5, BigDecimal.valueOf(item.getUnitPrice()));
                    psItem.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteOrderItem(int orderId, int orderItemId) throws SQLException {
        String select = "SELECT stock_item_id, quantity FROM order_items WHERE order_item_id = ? AND order_id = ?";
        String delete = "DELETE FROM order_items WHERE order_item_id = ? AND order_id = ?";
        String restoreStock = "UPDATE stock_items SET quantity = quantity + ? WHERE stock_item_id = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                int stockItemId;
                int quantity;
                try (PreparedStatement ps = conn.prepareStatement(select)) {
                    ps.setInt(1, orderItemId);
                    ps.setInt(2, orderId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Позиция заказа не найдена.");
                        }
                        stockItemId = rs.getInt("stock_item_id");
                        quantity = rs.getInt("quantity");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(delete)) {
                    ps.setInt(1, orderItemId);
                    ps.setInt(2, orderId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(restoreStock)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, stockItemId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteOrder(int orderId) throws SQLException {
        String selectItems = "SELECT stock_item_id, quantity FROM order_items WHERE order_id = ?";
        String restoreStock = "UPDATE stock_items SET quantity = quantity + ? WHERE stock_item_id = ?";
        String deleteItems = "DELETE FROM order_items WHERE order_id = ?";
        String deleteOrder = "DELETE FROM orders WHERE order_id = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psSel = conn.prepareStatement(selectItems);
                     PreparedStatement psRestore = conn.prepareStatement(restoreStock)) {
                    psSel.setInt(1, orderId);
                    try (ResultSet rs = psSel.executeQuery()) {
                        while (rs.next()) {
                            psRestore.setInt(1, rs.getInt("quantity"));
                            psRestore.setInt(2, rs.getInt("stock_item_id"));
                            psRestore.addBatch();
                        }
                    }
                    psRestore.executeBatch();
                }
                try (PreparedStatement ps = conn.prepareStatement(deleteItems)) {
                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(deleteOrder)) {
                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateOrderDate(int orderId, LocalDate date) throws SQLException {
        String sql = "UPDATE orders SET order_date = ? WHERE order_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }
}
