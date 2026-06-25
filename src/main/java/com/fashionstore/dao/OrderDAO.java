package com.fashionstore.dao;

import java.util.List;
import com.fashionstore.model.Order;

public interface OrderDAO {

    boolean placeOrder(Order order);

    // Returns the auto-generated order_id from DB, or -1 on failure
    int placeOrderAndGetId(Order order);

    Order getOrderById(int orderId);

    List<Order> getOrdersByUserId(int userId);

    List<Order> getAllOrders();

    List<Order> getOrdersByStatus(String status);

    boolean updateOrderStatus(int orderId, String status);

    boolean updatePaymentMethod(int orderId, String paymentMethod);

    boolean updateShippingAddress(int orderId, String shippingAddress);

    boolean cancelOrder(int orderId);

    boolean deleteOrder(int orderId);
}