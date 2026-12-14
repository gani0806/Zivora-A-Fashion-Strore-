package com.zivora.Service.impl;

import com.zivora.Repository.CustomerOrderRepository;
import com.zivora.Repository.UserRepository;
import com.zivora.Response.CreateOrderRequest;
import com.zivora.Response.OrderLineRequest;
import com.zivora.Response.OrderLineResponse;
import com.zivora.Response.OrderResponse;
import com.zivora.Response.ProductResponse;
import com.zivora.Response.ShippingAddressRequest;
import com.zivora.Response.ShippingAddressResponse;
import com.zivora.Service.CustomerOrderService;
import com.zivora.Service.ProductCatalogService;
import com.zivora.model.CustomerOrder;
import com.zivora.model.CustomerOrderLine;
import com.zivora.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerOrderServiceImpl implements CustomerOrderService {

    private static final int FREE_DELIVERY_THRESHOLD = 1499;
    private static final int DELIVERY_FEE = 99;

    private final CustomerOrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductCatalogService productCatalogService;

    @Override
    @Transactional
    public OrderResponse placeOrder(String email, CreateOrderRequest request) {
        User user = findUser(email);
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber("ZV-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT));
        order.setUser(user);
        order.setStatus("PLACED");
        order.setPaymentMethod("CASH_ON_DELIVERY");
        setShippingAddress(order, request.getShippingAddress());

        int subtotal = 0;
        int itemCount = 0;
        for (OrderLineRequest requestedItem : request.getItems()) {
            ProductResponse product = productCatalogService.getById(requestedItem.getProductId());
            if (!product.sizes().contains(requestedItem.getSize())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected size is not available.");
            }

            subtotal = Math.addExact(
                    subtotal,
                    Math.multiplyExact(product.price(), requestedItem.getQuantity())
            );
            itemCount = Math.addExact(itemCount, requestedItem.getQuantity());

            CustomerOrderLine orderLine = new CustomerOrderLine();
            orderLine.setProductId(product.id());
            orderLine.setProductName(product.name());
            orderLine.setBrand(product.brand());
            orderLine.setSize(requestedItem.getSize());
            orderLine.setQuantity(requestedItem.getQuantity());
            orderLine.setUnitPrice(product.price());
            orderLine.setImageUrl(product.imageUrl());
            order.addItem(orderLine);
        }

        int deliveryFee = subtotal >= FREE_DELIVERY_THRESHOLD ? 0 : DELIVERY_FEE;
        order.setTotalAmount(Math.addExact(subtotal, deliveryFee));
        order.setItemCount(itemCount);

        return toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(String email) {
        User user = findUser(email);
        return orderRepository.findAllByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(String email, String orderNumber) {
        User user = findUser(email);
        CustomerOrder order = orderRepository.findByOrderNumberAndUser_Id(orderNumber, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        return toResponse(order);
    }

    private User findUser(String email) {
        User user = userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again.");
        }
        return user;
    }

    private void setShippingAddress(CustomerOrder order, ShippingAddressRequest address) {
        order.setRecipientName(address.getName().trim());
        order.setRecipientEmail(address.getEmail().trim().toLowerCase(Locale.ROOT));
        order.setDeliveryAddress(address.getAddress().trim());
        order.setDeliveryCity(address.getCity().trim());
        order.setDeliveryPincode(address.getPincode().trim());
        order.setRecipientPhone(address.getPhone().trim());
    }

    private OrderResponse toResponse(CustomerOrder order) {
        ShippingAddressResponse address = new ShippingAddressResponse(
                order.getRecipientName(),
                order.getRecipientEmail(),
                order.getDeliveryAddress(),
                order.getDeliveryCity(),
                order.getDeliveryPincode(),
                order.getRecipientPhone()
        );
        List<OrderLineResponse> items = order.getItems().stream()
                .map(item -> new OrderLineResponse(
                        item.getProductId(),
                        item.getProductName(),
                        item.getBrand(),
                        item.getSize(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getImageUrl()
                ))
                .toList();

        return new OrderResponse(
                order.getOrderNumber(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getPaymentMethod(),
                order.getTotalAmount(),
                order.getItemCount(),
                address,
                items
        );
    }
}
