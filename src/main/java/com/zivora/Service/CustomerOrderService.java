package com.zivora.Service;

import com.zivora.Response.CreateOrderRequest;
import com.zivora.Response.OrderResponse;

import java.util.List;

public interface CustomerOrderService {

    OrderResponse placeOrder(String email, CreateOrderRequest request);

    List<OrderResponse> getOrders(String email);

    OrderResponse getOrder(String email, String orderNumber);
}
