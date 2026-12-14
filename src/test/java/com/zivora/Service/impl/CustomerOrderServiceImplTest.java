package com.zivora.Service.impl;

import com.zivora.Repository.CustomerOrderRepository;
import com.zivora.Repository.UserRepository;
import com.zivora.Response.CreateOrderRequest;
import com.zivora.Response.OrderLineRequest;
import com.zivora.Response.ProductResponse;
import com.zivora.Response.ShippingAddressRequest;
import com.zivora.Service.ProductCatalogService;
import com.zivora.model.CustomerOrder;
import com.zivora.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerOrderServiceImplTest {

    @Mock
    private CustomerOrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductCatalogService productCatalogService;

    @InjectMocks
    private CustomerOrderServiceImpl orderService;

    @Test
    void placesCashOnDeliveryOrderUsingServerCatalogPrices() {
        User user = new User();
        user.setId(7L);
        user.setEmail("shopper@example.com");
        when(userRepository.findByEmail("shopper@example.com")).thenReturn(user);
        when(productCatalogService.getById("zv-002")).thenReturn(new ProductResponse(
                "zv-002",
                "The Weekend Tote",
                "Common Ground",
                "Accessories",
                "An everyday carry-all.",
                1299,
                1999,
                "https://example.com/tote.jpg",
                "JUST IN",
                List.of("XS", "S", "M", "L", "XL")
        ));
        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest();
        OrderLineRequest line = new OrderLineRequest();
        line.setProductId("zv-002");
        line.setSize("M");
        line.setQuantity(1);
        request.setItems(java.util.List.of(line));

        ShippingAddressRequest address = new ShippingAddressRequest();
        address.setName("Customer");
        address.setEmail("SHOPPER@example.com");
        address.setAddress("12 Market Road");
        address.setCity("Pune");
        address.setPincode("411001");
        address.setPhone("+91 98765 43210");
        request.setShippingAddress(address);

        var response = orderService.placeOrder("SHOPPER@example.com", request);

        assertEquals(1398, response.totalAmount());
        assertEquals(1, response.itemCount());
        assertEquals("CASH_ON_DELIVERY", response.paymentMethod());
        assertEquals("PLACED", response.status());
        assertEquals("shopper@example.com", response.shippingAddress().email());
        assertEquals(1299, response.items().getFirst().unitPrice());

        ArgumentCaptor<CustomerOrder> orderCaptor = ArgumentCaptor.forClass(CustomerOrder.class);
        verify(orderRepository).save(orderCaptor.capture());
        assertEquals(user, orderCaptor.getValue().getUser());
    }

    @Test
    void doesNotReturnAnotherCustomersOrder() {
        User user = new User();
        user.setId(7L);
        when(userRepository.findByEmail("shopper@example.com")).thenReturn(user);
        when(orderRepository.findByOrderNumberAndUser_Id("ZV-OTHER", 7L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.getOrder("shopper@example.com", "ZV-OTHER")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(orderRepository).findByOrderNumberAndUser_Id("ZV-OTHER", 7L);
    }
}
