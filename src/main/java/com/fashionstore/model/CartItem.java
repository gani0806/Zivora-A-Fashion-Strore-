package com.fashionstore.model;

public class CartItem {

    private int cartItemId;
    private int cartId;
    private int productVariantId;
    private int quantity;
    private double price;

    // Default constructor
    public CartItem() {
    }

    // Parameterized constructor
    public CartItem(int cartItemId, int cartId, int productVariantId, int quantity, double price) {
        this.cartItemId = cartItemId;
        this.cartId = cartId;
        this.productVariantId = productVariantId;
        this.quantity = quantity;
        this.price = price;
    }

    // Constructor without cartItemId - useful while inserting new cart item
    public CartItem(int cartId, int productVariantId, int quantity, double price) {
        this.cartId = cartId;
        this.productVariantId = productVariantId;
        this.quantity = quantity;
        this.price = price;
    }

    public int getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(int cartItemId) {
        this.cartItemId = cartItemId;
    }

    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public int getProductVariantId() {
        return productVariantId;
    }

    public void setProductVariantId(int productVariantId) {
        this.productVariantId = productVariantId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
    
    @Override
    public String toString() {
        return "CartItem{" +
                "cartItemId=" + cartItemId +
                ", cartId=" + cartId +
                ", productVariantId=" + productVariantId +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}