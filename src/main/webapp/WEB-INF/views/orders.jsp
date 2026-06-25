<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.fashionstore.model.Order" %>
<%@ page import="com.fashionstore.model.OrderItem" %>
<%@ page import="com.fashionstore.controller.OrdersServlet.OrderWithDetails" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - My Orders</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/style.css?v=2.2">
    <style>
        .orders-container { max-width: 1000px; margin: 40px auto; padding: 0 20px; }
        .orders-container h1 { font-size: 28px; font-weight: 900; margin-bottom: 30px; border-bottom: 2px solid #eee; padding-bottom: 15px; }
        .order-card { background: #fff; padding: 25px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); margin-bottom: 20px; border-left: 5px solid #ff5a1f; }
        .order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; border-bottom: 1px solid #eee; padding-bottom: 15px; }
        .order-id { font-weight: 800; font-size: 18px; }
        .order-date { color: #888; font-size: 14px; }
        .order-body { display: flex; justify-content: space-between; align-items: center; }
        .order-total { font-size: 20px; font-weight: 800; color: #111; }
        .order-status { display: inline-block; padding: 5px 12px; border-radius: 20px; font-size: 12px; font-weight: 700; background: #e6f9e6; color: #2e7d32; text-transform: uppercase; }
        .order-status.cancelled { background: #fce4e4; color: #c62828; }
        .order-details p { margin: 5px 0; font-size: 14px; color: #555; }
        .empty-orders { text-align: center; padding: 60px 0; }
        .empty-orders h3 { font-size: 22px; margin-bottom: 10px; color: #333; }
        .primary-btn { background: #111; color: #fff; padding: 12px 25px; border-radius: 8px; text-decoration: none; display: inline-block; margin-top: 15px; font-weight: 600; }
        .primary-btn:hover { background: #ff5a1f; }
        .item-row { display: flex; gap: 15px; margin-bottom: 10px; align-items: center; }
        .item-thumb { width: 50px; height: 50px; object-fit: cover; border-radius: 8px; background: #eee; }
        .item-info { flex: 1; }
        .item-name { font-weight: 600; font-size: 14px; }
        .item-qty { font-size: 13px; color: #777; margin-top: 2px; }
    </style>
</head>
<body>
    <jsp:include page="partials/navbar.jsp" />

    <main>
        <div class="orders-container">
            <h1>My Orders</h1>

            <%
                List<OrderWithDetails> orders =
                    (List<OrderWithDetails>) request.getAttribute("ordersWithDetails");

                if (orders == null || orders.isEmpty()) {
            %>
                <div class="empty-orders">
                    <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="#ccc" stroke-width="1.5" style="margin: 0 auto 15px; display:block;">
                        <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path>
                        <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
                        <line x1="12" y1="22.08" x2="12" y2="12"></line>
                    </svg>
                    <h3>You haven't placed any orders yet.</h3>
                    <p style="color:#777;">Start shopping to see your history here.</p>
                    <a href="products" class="primary-btn">Start Shopping</a>
                </div>
            <%
                } else {
                    for (OrderWithDetails owd : orders) {
                        Order o = owd.order;
                        String statusClass = "Cancelled".equalsIgnoreCase(o.getStatus()) ? "cancelled" : "";
            %>
                <div class="order-card">
                    <div class="order-header">
                        <div>
                            <span class="order-id">Order #ZIV-<%= o.getOrderId() %></span>
                            <div class="order-date"><%= o.getOrderDate() %></div>
                        </div>
                        <span class="order-status <%= statusClass %>"><%= o.getStatus() %></span>
                    </div>

                    <!-- Order Items from DB -->
                    <div style="margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 15px;">
                        <% 
                            if (owd.items != null && !owd.items.isEmpty()) {
                                for (OrderItem item : owd.items) {
                        %>
                            <div class="item-row">
                                <div class="item-info">
                                    <div class="item-name">Product Variant #<%= item.getProductVariantId() %></div>
                                    <div class="item-qty">Qty: <%= item.getQuantity() %> &times; &#8377;<%= String.format("%.2f", item.getPrice()) %></div>
                                </div>
                                <div style="font-weight:700;">&#8377;<%= String.format("%.2f", item.getPrice() * item.getQuantity()) %></div>
                            </div>
                        <%
                                }
                            } else {
                        %>
                            <p style="color:#aaa; font-size:13px;">Item details not available.</p>
                        <%
                            }
                        %>
                    </div>

                    <div class="order-body">
                        <div class="order-details">
                            <p><strong>Payment:</strong> <%= o.getPaymentMethod() %></p>
                            <p><strong>Shipping To:</strong> <%= o.getShippingAddress() %></p>
                        </div>
                        <div style="text-align: right;">
                            <div class="order-total" style="margin-bottom: 10px;">
                                &#8377;<%= String.format("%.2f", o.getTotalAmount()) %>
                            </div>
                            <% if (!"Cancelled".equalsIgnoreCase(o.getStatus())) { %>
                                <form action="orders" method="post" style="display: inline;">
                                    <input type="hidden" name="action" value="cancel">
                                    <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                    <button type="submit"
                                        style="background: transparent; border: 1px solid #c62828; color: #c62828; padding: 6px 15px; border-radius: 6px; cursor: pointer; font-size: 13px; font-weight: 600; transition: 0.3s;"
                                        onmouseover="this.style.background='#fce4e4'"
                                        onmouseout="this.style.background='transparent'">Cancel Order</button>
                                </form>
                            <% } %>
                        </div>
                    </div>
                </div>
            <%
                    }
                }
            %>
        </div>
    </main>

    <jsp:include page="partials/footer.jsp" />
</body>
</html>
