package com.fashionstore.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DebugCart {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("--- Table: cart ---");
            String sqlCart = "SELECT * FROM cart";
            try (PreparedStatement ps = conn.prepareStatement(sqlCart);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println("CartID: " + rs.getInt("cart_id") + " | UserID: " + rs.getInt("user_id"));
                }
            }
            
            System.out.println("--- Table: cart_items ---");
            String sqlItems = "SELECT * FROM cart_items";
            try (PreparedStatement ps = conn.prepareStatement(sqlItems);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println("ItemID: " + rs.getInt("cart_item_id") + " | CartID: " + rs.getInt("cart_id") + " | ProdID: " + rs.getInt("product_id") + " | Qty: " + rs.getInt("quantity"));
                }
            }
            
            System.out.println("--- Table: products ---");
            String sqlProd = "SELECT product_id, product_name FROM products LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(sqlProd);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println("ProdID: " + rs.getInt("product_id") + " | Name: " + rs.getString("product_name"));
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
