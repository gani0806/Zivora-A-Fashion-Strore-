package com.fashionstore.model;

import java.io.Serializable;

public class ProductDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String title;
    private String desc;
    private String price;
    private String oldPrice;
    private String badge;
    private String badgeClass;
    private String gradient;
    private int categoryId;
    private boolean isOffer;
    private String type;
    private int stock;

    private String rawImageUrl;

    public ProductDTO(int id, String title, String desc, String price, String oldPrice, String badge, String badgeClass, String gradient, int categoryId, boolean isOffer, String type, int stock, String rawImageUrl) {
        this.id = id;
        this.title = title;
        this.desc = desc;
        this.price = price;
        this.oldPrice = oldPrice;
        this.badge = badge;
        this.badgeClass = badgeClass;
        this.gradient = gradient;
        this.categoryId = categoryId;
        this.isOffer = isOffer;
        this.type = type;
        this.stock = stock;
        this.rawImageUrl = rawImageUrl;
    }

    public String getRawImageUrl() { return rawImageUrl; }


    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDesc() { return desc; }
    public String getPrice() { return price; }
    public String getOldPrice() { return oldPrice; }
    public String getBadge() { return badge; }
    public String getBadgeClass() { return badgeClass; }
    public String getGradient() { return gradient; }
    public int getCategoryId() { return categoryId; }
    public boolean isOffer() { return isOffer; }
    public String getType() { return type; }
    public int getStock() { return stock; }
}
