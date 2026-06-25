package com.fashionstore.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.ProductDAO;
import com.fashionstore.model.Product;
import com.fashionstore.util.DBConnection;

public class ProductDAOImpl implements ProductDAO {

    @Override
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products(category_id, product_name, description, discount_percent, image_url, is_active) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getDescription());
            ps.setDouble(4, product.getDiscountPercent());
            ps.setString(5, product.getImageUrl());
            ps.setBoolean(6, product.isActive());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Product getProductById(int productId) {
        String sql = "SELECT p.*, (SELECT COALESCE(SUM(stock_quantity), 0) FROM product_variant WHERE product_id = p.product_id) as total_stock " +
                     "FROM products p " +
                     "WHERE p.product_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = mapResultSetToProduct(rs);
                    p.setStock(getTotalStock(p.getProductId()));
                    return p;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY product_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> getActiveProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE is_active = 1 ORDER BY product_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = mapResultSetToProduct(rs);
                p.setStock(getTotalStock(p.getProductId()));
                products.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public List<Product> getProductsByCategoryId(int categoryId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE category_id = ? AND is_active = 1 ORDER BY product_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = mapResultSetToProduct(rs);
                    p.setStock(getTotalStock(p.getProductId()));
                    products.add(p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return products;
    }

    private int getTotalStock(int productId) {
        String sql = "SELECT SUM(stock_quantity) FROM product_variant WHERE product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<Product> searchProductsByName(String keyword) {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products WHERE is_active = 1 AND (product_name LIKE ? OR description LIKE ?) ORDER BY product_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = mapResultSetToProduct(rs);
                    p.setStock(getTotalStock(p.getProductId()));
                    products.add(p);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> filterProductsByCategory(int categoryId) {
        return getProductsByCategoryId(categoryId);
    }

    @Override
    public List<Product> filterProductsByPriceRange(double minPrice, double maxPrice) {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT DISTINCT p.*, SUM(pv.stock_quantity) as total_stock " +
                     "FROM products p " +
                     "LEFT JOIN product_variant pv ON p.product_id = pv.product_id " +
                     "WHERE p.is_active = 1 AND p.discount_percent * 60 BETWEEN ? AND ? " +
                     "GROUP BY p.product_id " +
                     "ORDER BY p.product_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDouble(1, minPrice);
            ps.setDouble(2, maxPrice);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> filterProductsByDiscount(double minDiscount) {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products WHERE discount_percent >= ? ORDER BY discount_percent DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDouble(1, minDiscount);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> filterProductsByCategoryAndPrice(int categoryId, double minPrice, double maxPrice) {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT DISTINCT p.* " +
                     "FROM products p " +
                     "JOIN product_variants pv ON p.product_id = pv.product_id " +
                     "WHERE p.category_id = ? AND pv.price BETWEEN ? AND ? " +
                     "ORDER BY p.product_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            ps.setDouble(2, minPrice);
            ps.setDouble(3, maxPrice);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> filterProductsByCategoryPriceAndDiscount(int categoryId, double minPrice, double maxPrice, double minDiscount) {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT DISTINCT p.* " +
                     "FROM products p " +
                     "JOIN product_variants pv ON p.product_id = pv.product_id " +
                     "WHERE p.category_id = ? AND pv.price BETWEEN ? AND ? AND p.discount_percent >= ? " +
                     "ORDER BY p.discount_percent DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            ps.setDouble(2, minPrice);
            ps.setDouble(3, maxPrice);
            ps.setDouble(4, minDiscount);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> sortProductsByPriceLowToHigh() {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT DISTINCT p.* " +
                     "FROM products p " +
                     "JOIN product_variants pv ON p.product_id = pv.product_id " +
                     "ORDER BY pv.price ASC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> sortProductsByPriceHighToLow() {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT DISTINCT p.* " +
                     "FROM products p " +
                     "JOIN product_variants pv ON p.product_id = pv.product_id " +
                     "ORDER BY pv.price DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public List<Product> sortProductsByNewest() {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY product_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET category_id = ?, product_name = ?, description = ?, discount_percent = ?, image_url = ?, is_active = ? WHERE product_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getDescription());
            ps.setDouble(4, product.getDiscountPercent());
            ps.setString(5, product.getImageUrl());
            ps.setBoolean(6, product.isActive());
            ps.setInt(7, product.getProductId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateProductStatus(int productId, boolean active) {
        String sql = "UPDATE products SET is_active = ? WHERE product_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private Product mapResultSetToProduct(ResultSet rs) throws Exception {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setProductName(rs.getString("product_name"));
        product.setDescription(rs.getString("description"));
        product.setDiscountPercent(rs.getDouble("discount_percent"));
        product.setImageUrl(rs.getString("image_url"));
        product.setActive(rs.getBoolean("is_active"));
        // Stock is fetched separately via getTotalStock() after this call
        return product;
    }

    public List<com.fashionstore.model.ProductVariant> getVariantsByProductId(int productId) {
        List<com.fashionstore.model.ProductVariant> variants = new ArrayList<>();
        String sql = "SELECT * FROM product_variant WHERE product_id = ? AND is_available = 1";

        try (Connection con = com.fashionstore.util.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.fashionstore.model.ProductVariant v = new com.fashionstore.model.ProductVariant();
                    v.setProductVariantId(rs.getInt("product_size_id"));
                    v.setProductId(rs.getInt("product_id"));
                    v.setSizeLabel(rs.getString("size_label"));
                    v.setStockQuantity(rs.getInt("stock_quantity"));
                    v.setSkuCode(rs.getString("sku_code"));
                    v.setAvailable(rs.getBoolean("is_available"));
                    variants.add(v);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return variants;
    }
}