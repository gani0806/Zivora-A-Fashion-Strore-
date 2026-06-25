package com.fashionstore.model;

public class ProductVariant {

    private int productVariantId;
    private int productId;
    private String sizeLabel;
    private int stockQuantity;
    private String skuCode;
    private boolean available;

    // Default constructor
    public ProductVariant() {
    }

    // Parameterized constructor
    public ProductVariant(int productVariantId, int productId, String sizeLabel,
                          int stockQuantity, String skuCode, boolean available) {
        this.productVariantId = productVariantId;
        this.productId = productId;
        this.sizeLabel = sizeLabel;
        this.stockQuantity = stockQuantity;
        this.skuCode = skuCode;
        this.available = available;
    }

    // Constructor without productVariantId - useful while inserting new variant
    public ProductVariant(int productId, String sizeLabel,
                          int stockQuantity, String skuCode, boolean available) {
        this.productId = productId;
        this.sizeLabel = sizeLabel;
        this.stockQuantity = stockQuantity;
        this.skuCode = skuCode;
        this.available = available;
    }

    public int getProductVariantId() {
        return productVariantId;
    }

    public void setProductVariantId(int productVariantId) {
        this.productVariantId = productVariantId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getSizeLabel() {
        return sizeLabel;
    }

    public void setSizeLabel(String sizeLabel) {
        this.sizeLabel = sizeLabel;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "ProductVariant{" +
                "productVariantId=" + productVariantId +
                ", productId=" + productId +
                ", sizeLabel='" + sizeLabel + '\'' +
                ", stockQuantity=" + stockQuantity +
                ", skuCode='" + skuCode + '\'' +
                ", available=" + available +
                '}';
    }
}