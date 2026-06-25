package com.fashionstore.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.ProductVariantDAO;
import com.fashionstore.model.ProductVariant;
import com.fashionstore.util.DBConnection;

public class ProductVariantDAOImpl implements ProductVariantDAO {

    @Override
    public boolean addProductVariant(ProductVariant productVariant) {
        String sql = "INSERT INTO product_variants(product_id, size_label, stock_quantity, sku_code, available) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productVariant.getProductId());
            ps.setString(2, productVariant.getSizeLabel());
            ps.setInt(3, productVariant.getStockQuantity());
            ps.setString(4, productVariant.getSkuCode());
            ps.setBoolean(5, productVariant.isAvailable());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public ProductVariant getProductVariantById(int productVariantId) {
        String sql = "SELECT * FROM product_variants WHERE product_variant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productVariantId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProductVariant(rs);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<ProductVariant> getVariantsByProductId(int productId) {
        List<ProductVariant> productVariants = new ArrayList<>();

        String sql = "SELECT * FROM product_variants WHERE product_id = ? ORDER BY product_variant_id ASC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productVariants.add(mapResultSetToProductVariant(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return productVariants;
    }

    @Override
    public List<ProductVariant> getAvailableVariantsByProductId(int productId) {
        List<ProductVariant> productVariants = new ArrayList<>();

        String sql = "SELECT * FROM product_variants WHERE product_id = ? AND available = true AND stock_quantity > 0 ORDER BY product_variant_id ASC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productVariants.add(mapResultSetToProductVariant(rs));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return productVariants;
    }

    @Override
    public ProductVariant getVariantByProductIdAndSize(int productId, String sizeLabel) {
        String sql = "SELECT * FROM product_variants WHERE product_id = ? AND size_label = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setString(2, sizeLabel);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProductVariant(rs);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean updateProductVariant(ProductVariant productVariant) {
        String sql = "UPDATE product_variants SET product_id = ?, size_label = ?, stock_quantity = ?, sku_code = ?, available = ? WHERE product_variant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productVariant.getProductId());
            ps.setString(2, productVariant.getSizeLabel());
            ps.setInt(3, productVariant.getStockQuantity());
            ps.setString(4, productVariant.getSkuCode());
            ps.setBoolean(5, productVariant.isAvailable());
            ps.setInt(6, productVariant.getProductVariantId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateStockQuantity(int productVariantId, int stockQuantity) {
        String sql = "UPDATE product_variants SET stock_quantity = ? WHERE product_variant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, stockQuantity);
            ps.setInt(2, productVariantId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean reduceStockQuantity(int productVariantId, int quantity) {
        String sql = "UPDATE product_variants " +
                     "SET stock_quantity = stock_quantity - ? " +
                     "WHERE product_variant_id = ? AND stock_quantity >= ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, productVariantId);
            ps.setInt(3, quantity);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateAvailability(int productVariantId, boolean available) {
        String sql = "UPDATE product_variants SET available = ? WHERE product_variant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBoolean(1, available);
            ps.setInt(2, productVariantId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteProductVariant(int productVariantId) {
        String sql = "DELETE FROM product_variants WHERE product_variant_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productVariantId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private ProductVariant mapResultSetToProductVariant(ResultSet rs) throws Exception {
        ProductVariant productVariant = new ProductVariant();

        productVariant.setProductVariantId(rs.getInt("product_variant_id"));
        productVariant.setProductId(rs.getInt("product_id"));
        productVariant.setSizeLabel(rs.getString("size_label"));
        productVariant.setStockQuantity(rs.getInt("stock_quantity"));
        productVariant.setSkuCode(rs.getString("sku_code"));
        productVariant.setAvailable(rs.getBoolean("available"));

        return productVariant;
    }
}