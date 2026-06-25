package com.fashionstore.dao;

import java.util.List;
import com.fashionstore.model.ProductVariant;

public interface ProductVariantDAO {

    boolean addProductVariant(ProductVariant productVariant);

    ProductVariant getProductVariantById(int productVariantId);

    List<ProductVariant> getVariantsByProductId(int productId);

    List<ProductVariant> getAvailableVariantsByProductId(int productId);

    ProductVariant getVariantByProductIdAndSize(int productId, String sizeLabel);

    boolean updateProductVariant(ProductVariant productVariant);

    boolean updateStockQuantity(int productVariantId, int stockQuantity);

    boolean reduceStockQuantity(int productVariantId, int quantity);

    boolean updateAvailability(int productVariantId, boolean available);

    boolean deleteProductVariant(int productVariantId);
}