package com.fashionstore.model;

import java.io.Serializable;
import java.util.List;

public class OrderWithItems implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public Order order;
    public List<SessionCartItem> items;
    
    public OrderWithItems(Order order, List<SessionCartItem> items) {
        this.order = order;
        this.items = items;
    }
}
