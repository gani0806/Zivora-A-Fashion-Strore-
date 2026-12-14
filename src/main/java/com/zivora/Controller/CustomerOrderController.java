package com.zivora.Controller;

import com.zivora.Response.CreateOrderRequest;
import com.zivora.Response.OrderResponse;
import com.zivora.Service.CustomerOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class CustomerOrderController {

    private final CustomerOrderService customerOrderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(
            Authentication authentication,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return customerOrderService.placeOrder(authentication.getName(), request);
    }

    @GetMapping
    public List<OrderResponse> getOrders(Authentication authentication) {
        return customerOrderService.getOrders(authentication.getName());
    }

    @GetMapping("/{orderNumber}")
    public OrderResponse getOrder(
            Authentication authentication,
            @PathVariable String orderNumber
    ) {
        return customerOrderService.getOrder(authentication.getName(), orderNumber);
    }
}
