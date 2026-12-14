package com.zivora.Controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerOrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void customerCanSignUpPlaceCodOrderAndSeeOnlyTheirOrders() throws Exception {
        String email = "store-test-" + UUID.randomUUID() + "@example.com";
        String signup = """
                {
                  "fullName": "Store Test",
                  "email": "%s",
                  "password": "strong-test-password",
                  "mobile": "+91 98765 43210"
                }
                """.formatted(email);

        String authBody = mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signup))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jwt").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String token = getJsonString(authBody, "jwt");

        String request = """
                {
                  "items": [{"productId": "zv-002", "size": "M", "quantity": 1}],
                  "shippingAddress": {
                    "name": "Store Test",
                    "email": "%s",
                    "address": "12 Market Road",
                    "city": "Pune",
                    "pincode": "411001",
                    "phone": "+91 98765 43210"
                  }
                }
                """.formatted(email);

        String orderBody = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.paymentMethod").value("CASH_ON_DELIVERY"))
                .andExpect(jsonPath("$.totalAmount").value(1398))
                .andExpect(jsonPath("$.itemCount").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String orderNumber = getJsonString(orderBody, "orderNumber");

        mockMvc.perform(get("/api/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderNumber").value(orderNumber));

        mockMvc.perform(get("/api/orders/{orderNumber}", orderNumber)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingAddress.email").value(email));

        String otherSignup = """
                {
                  "fullName": "Another Customer",
                  "email": "other-%s@example.com",
                  "password": "strong-test-password",
                  "mobile": "+91 98765 43211"
                }
                """.formatted(UUID.randomUUID());
        String otherAuthBody = mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(otherSignup))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String otherToken = getJsonString(otherAuthBody, "jwt");

        mockMvc.perform(get("/api/orders/{orderNumber}", orderNumber)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
    }

    private String getJsonString(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(json);
        assertTrue(matcher.find(), "Response must contain " + field);
        return matcher.group(1);
    }
}
