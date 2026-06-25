package com.fashionstore.util;

import com.fashionstore.model.SessionCartItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DBCartSync {

    public static void saveCart(int userId, List<SessionCartItem> cart) {
        if (cart == null) return;
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) return;
            conn.setAutoCommit(false);

            // 1. Get or Create ONE Unique Cart for this user
            int cartId = -1;
            String selectSql = "SELECT cart_id FROM cart WHERE user_id = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) cartId = rs.getInt("cart_id");
                }
            }
            
            if (cartId == -1) {
                // Handle tables that might have created_at/updated_at columns
                String insertCartSql = "INSERT INTO cart (user_id, created_at, updated_at) VALUES (?, NOW(), NOW())";
                try (PreparedStatement ps = conn.prepareStatement(insertCartSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) cartId = rs.getInt(1);
                    }
                } catch (Exception e) {
                    // Fallback if timestamps are handled by DB defaults
                    try (PreparedStatement ps2 = conn.prepareStatement("INSERT INTO cart (user_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps2.setInt(1, userId);
                        ps2.executeUpdate();
                        try (ResultSet rs = ps2.getGeneratedKeys()) {
                            if (rs.next()) cartId = rs.getInt(1);
                        }
                    }
                }
            }
            
            if (cartId != -1) {
                // 2. Clear old items
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE cart_id = ?")) {
                    ps.setInt(1, cartId);
                    ps.executeUpdate();
                }
                
                // 3. Insert new items with explicit unit prices
                if (!cart.isEmpty()) {
                    String sql = "INSERT INTO cart_items (cart_id, product_id, size_label, quantity, unit_price, added_at) VALUES (?, ?, ?, ?, ?, NOW())";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        for (SessionCartItem item : cart) {
                            String cleanId = item.getId().replaceAll("[^0-9]", "");
                            if (cleanId.isEmpty()) continue;
                            
                            ps.setInt(1, cartId);
                            ps.setInt(2, Integer.parseInt(cleanId));
                            ps.setString(3, "Standard"); 
                            ps.setInt(4, item.getQuantity());
                            ps.setDouble(5, item.getPrice());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                conn.commit();
                System.out.println("[DB Sync] Successfully saved " + cart.size() + " items for User " + userId);
            }
            
        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (Exception re) {}
            System.err.println("[DB Sync Error] " + e.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ce) {}
        }
    }

    public static List<SessionCartItem> loadCart(int userId) {
        List<SessionCartItem> cart = new ArrayList<>();
        String sql = "SELECT ci.product_id, ci.quantity, ci.unit_price, p.product_name, p.image_url " +
                     "FROM cart c " +
                     "JOIN cart_items ci ON c.cart_id = ci.cart_id " +
                     "LEFT JOIN products p ON ci.product_id = p.product_id " +
                     "WHERE c.user_id = ?";
                     
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = String.valueOf(rs.getInt("product_id"));
                    int qty = rs.getInt("quantity");
                    double price = rs.getDouble("unit_price");
                    String title = rs.getString("product_name");
                    if (title == null) title = "Product #" + id;
                    
                    String img = rs.getString("image_url");
                    if (img == null || img.isEmpty()) {
                        img = "assets/img/products/default.jpg";
                    } else if (!img.startsWith("http") && !img.startsWith("/") && !img.startsWith("assets")) {
                        img = "assets/img/products/" + img;
                    }
                    
                    cart.add(new SessionCartItem(id, title, price, img, qty));
                }
            }
            System.out.println("[DB Load] Found " + cart.size() + " items for User " + userId);
        } catch (Exception e) {
            System.err.println("[DB Load Error] " + e.getMessage());
        }
        return cart;
    }
}
