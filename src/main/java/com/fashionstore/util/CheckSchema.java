package com.fashionstore.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

public class CheckSchema {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            
            System.out.println("--- Table: cart ---");
            try (ResultSet rs = meta.getColumns(null, null, "cart", null)) {
                while (rs.next()) {
                    System.out.println(rs.getString("COLUMN_NAME") + " - " + rs.getString("TYPE_NAME"));
                }
            }
            
            System.out.println("--- Table: cart_items ---");
            try (ResultSet rs = meta.getColumns(null, null, "cart_items", null)) {
                while (rs.next()) {
                    System.out.println(rs.getString("COLUMN_NAME") + " - " + rs.getString("TYPE_NAME"));
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
