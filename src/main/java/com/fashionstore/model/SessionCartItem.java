package com.fashionstore.model;

import java.io.Serializable;

public class SessionCartItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String title;
    private double price;
    private String image;
    private int quantity;

    public SessionCartItem(String id, String title, double price, String image, int quantity) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.image = image;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public double getPrice() { return price; }
    public String getImage() { return image; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
