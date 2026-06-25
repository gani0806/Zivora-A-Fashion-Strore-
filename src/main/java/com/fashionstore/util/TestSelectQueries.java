package com.fashionstore.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.fashionstore.util.DBConnection;

public class TestSelectQueries {

    public static void main(String[] args) {

        testUsers();
        testCategories();
        testProducts();
        testProductVariants();
        testCart();
        testCartItems();
        testOrders();
        testOrderItems();
    }

    public static void testUsers() {
        String sql = "SELECT * FROM users";

        System.out.println("\n========== USERS ==========");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("user_id") + " | " +
                        rs.getString("full_name") + " | " +
                        rs.getString("email") + " | " +
                        rs.getString("phone") + " | " +
                        rs.getString("password") + " | " +
                        rs.getString("gender") + " | " +
                        rs.getString("address")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void testCategories() {
        String sql = "SELECT * FROM categories";

        System.out.println("\n========== CATEGORIES ==========");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("category_id") + " | " +
                        rs.getString("category_name") + " | " +
                        rs.getString("description") + " | Active: " +
                        rs.getBoolean("is_active")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void testProducts() {
        String sql = "SELECT p.product_id, p.category_id, c.category_name, " +
                     "p.product_name, p.description, p.discount_percent, p.image_url, p.is_active " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id";

        System.out.println("\n========== PRODUCTS ==========");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("product_id") + " | Category ID: " +
                        rs.getInt("category_id") + " | Category: " +
                        rs.getString("category_name") + " | Product: " +
                        rs.getString("product_name") + " | Description: " +
                        rs.getString("description") + " | Discount: " +
                        rs.getDouble("discount_percent") + "% | Image: " +
                        rs.getString("image_url") + " | Active: " +
                        rs.getBoolean("is_active")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void testProductVariants() {
        System.out.println("\n========== PRODUCT VARIANTS ==========");

        String sql = "SELECT * FROM product_variant";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                    rs.getInt("product_size_id") + " | " +
                    rs.getInt("product_id") + " | " +
                    rs.getString("size_label") + " | " +
                    rs.getInt("stock_quantity") + " | " +
                    rs.getString("sku_code") + " | " +
                    rs.getBoolean("is_available")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void testCart() {
        String sql = "SELECT c.cart_id, c.user_id, u.full_name, c.created_at, c.updated_at " +
                     "FROM cart c " +
                     "JOIN users u ON c.user_id = u.user_id";

        System.out.println("\n========== CART ==========");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("cart_id") + " | User ID: " +
                        rs.getInt("user_id") + " | User: " +
                        rs.getString("full_name") + " | Created At: " +
                        rs.getTimestamp("created_at") + " | Updated At: " +
                        rs.getTimestamp("updated_at")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void testCartItems() {
        String sql = "SELECT ci.cart_item_id, ci.cart_id, u.full_name, " +
                     "ci.product_id, p.product_name, ci.size_label, ci.quantity, ci.unit_price, ci.added_at " +
                     "FROM cart_items ci " +
                     "JOIN cart c ON ci.cart_id = c.cart_id " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "JOIN products p ON ci.product_id = p.product_id";

        System.out.println("\n========== CART ITEMS ==========");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("cart_item_id") + " | Cart ID: " +
                        rs.getInt("cart_id") + " | User: " +
                        rs.getString("full_name") + " | Product ID: " +
                        rs.getInt("product_id") + " | Product: " +
                        rs.getString("product_name") + " | Size: " +
                        rs.getString("size_label") + " | Qty: " +
                        rs.getInt("quantity") + " | Unit Price: " +
                        rs.getDouble("unit_price") + " | Added At: " +
                        rs.getTimestamp("added_at")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void testOrders() {
        String sql = "SELECT o.order_id, o.user_id, u.full_name, o.order_date, " +
                     "o.total_amount, o.payment_method, o.order_status, o.delivery_address " +
                     "FROM orders o " +
                     "JOIN users u ON o.user_id = u.user_id";

        System.out.println("\n========== ORDERS ==========");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("order_id") + " | User ID: " +
                        rs.getInt("user_id") + " | User: " +
                        rs.getString("full_name") + " | Order Date: " +
                        rs.getTimestamp("order_date") + " | Total: " +
                        rs.getDouble("total_amount") + " | Payment: " +
                        rs.getString("payment_method") + " | Status: " +
                        rs.getString("order_status") + " | Address: " +
                        rs.getString("delivery_address")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void testOrderItems() {
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.product_id, " +
                     "oi.product_name, oi.quantity, oi.unit_price, oi.subtotal, oi.size_label " +
                     "FROM order_items oi";

        System.out.println("\n========== ORDER ITEMS ==========");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("order_item_id") + " | Order ID: " +
                        rs.getInt("order_id") + " | Product ID: " +
                        rs.getInt("product_id") + " | Product: " +
                        rs.getString("product_name") + " | Qty: " +
                        rs.getInt("quantity") + " | Unit Price: " +
                        rs.getDouble("unit_price") + " | Subtotal: " +
                        rs.getDouble("subtotal") + " | Size: " +
                        rs.getString("size_label")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}