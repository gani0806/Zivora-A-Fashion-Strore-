<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Your Cart</title>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/style.css">
    <link rel="stylesheet" href="assets/css/cart.css">
</head>
<body>

    <jsp:include page="partials/navbar.jsp" />

    <main>
        <section class="cart-section">
            <div class="cart-header">
                <h1>Shopping Cart</h1>
                <p>Review your items before checkout</p>
            </div>

            <div class="cart-content">
                <div class="cart-items">
                    <%@ page import="java.util.List" %>
                    <%@ page import="com.fashionstore.model.SessionCartItem" %>
                    <%
                        List<SessionCartItem> cartItems = (List<SessionCartItem>) request.getAttribute("cartItems");
                        if (cartItems == null || cartItems.isEmpty()) {
                    %>
                    <div class="cart-empty" style="text-align: center; padding: 50px 0;">
                        <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="#cccccc" stroke-width="1" style="margin: 0 auto 20px;">
                            <circle cx="9" cy="21" r="1"></circle>
                            <circle cx="20" cy="21" r="1"></circle>
                            <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
                        </svg>
                        <h3 style="font-size: 24px; color: #333; margin-bottom: 10px;">Your cart is empty</h3>
                        <p style="color: #777; margin-bottom: 24px;">Looks like you haven't added anything to your cart yet.</p>
                        <a href="products" class="primary-btn" style="background: #111; color: #fff; padding: 12px 30px; border-radius: 8px; text-decoration: none; font-weight: 600;">Continue Shopping</a>
                    </div>
                    <%
                        } else {
                            for (SessionCartItem item : cartItems) {
                    %>
                    <div class="cart-item-row" style="display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #eee; padding: 20px 0;">
                        <div class="item-info" style="display: flex; align-items: center; gap: 20px;">
                            <div class="item-img" style="width: 80px; height: 100px; background: url('<%= item.getImage() %>') center/cover; border-radius: 8px;"></div>
                            <div>
                                <h3 style="font-size: 18px; margin-bottom: 8px; color: #111;"><%= item.getTitle() %></h3>
                                <p style="color: #ff5a1f; font-weight: 600;">&#8377;<%= item.getPrice() %></p>
                            </div>
                        </div>
                        <div class="item-actions" style="display: flex; align-items: center; gap: 20px;">
                            <div class="qty-control" style="display: flex; align-items: center; gap: 10px; border: 1px solid #ddd; padding: 5px 15px; border-radius: 30px;">
                                <form action="cart" method="post" style="margin: 0;">
                                    <input type="hidden" name="action" value="decrement">
                                    <input type="hidden" name="id" value="<%= item.getId() %>">
                                    <button type="submit" style="border: none; background: transparent; font-size: 18px; cursor: pointer;">-</button>
                                </form>
                                <span style="font-weight: 600;"><%= item.getQuantity() %></span>
                                <form action="cart" method="post" style="margin: 0;">
                                    <input type="hidden" name="action" value="increment">
                                    <input type="hidden" name="id" value="<%= item.getId() %>">
                                    <button type="submit" style="border: none; background: transparent; font-size: 18px; cursor: pointer;">+</button>
                                </form>
                            </div>
                            <form action="cart" method="post" style="margin: 0;">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="id" value="<%= item.getId() %>">
                                <button type="submit" style="border: none; background: transparent; color: #999; text-decoration: underline; cursor: pointer;">Remove</button>
                            </form>
                            <div style="font-weight: 700; font-size: 18px; min-width: 80px; text-align: right;">
                                &#8377;<%= item.getPrice() * item.getQuantity() %>
                            </div>
                        </div>
                    </div>
                    <%
                            }
                        }
                    %>
                </div>

                <% if (cartItems != null && !cartItems.isEmpty()) { 
                    Double subtotal = (Double) request.getAttribute("subtotal");
                    Double tax = (Double) request.getAttribute("tax");
                    Double total = (Double) request.getAttribute("total");
                %>
                <div class="cart-summary" style="background: #fafafa; padding: 30px; border-radius: 12px; margin-top: 40px; max-width: 400px; margin-left: auto;">
                    <h3 style="font-size: 20px; border-bottom: 1px solid #eee; padding-bottom: 15px; margin-bottom: 20px;">Order Summary</h3>
                    <div style="display: flex; justify-content: space-between; margin-bottom: 12px; color: #555;">
                        <span>Subtotal</span>
                        <span>&#8377;<%= String.format("%.2f", subtotal) %></span>
                    </div>
                    <div style="display: flex; justify-content: space-between; margin-bottom: 20px; color: #555;">
                        <span>Estimated Tax (18%)</span>
                        <span>&#8377;<%= String.format("%.2f", tax) %></span>
                    </div>
                    <div style="display: flex; justify-content: space-between; font-size: 22px; font-weight: 800; border-top: 1px solid #eee; padding-top: 20px; margin-bottom: 30px;">
                        <span>Total</span>
                        <span>&#8377;<%= String.format("%.2f", total) %></span>
                    </div>
                    <a href="checkout" style="display: block; width: 100%; text-align: center; background: #ff5a1f; color: #fff; padding: 15px 0; border-radius: 8px; font-weight: 700; text-decoration: none; font-size: 16px; transition: background 0.3s;">
                        Proceed to Checkout
                    </a>
                </div>
                <% } %>
            </div>
        </section>
    </main>

    <jsp:include page="partials/footer.jsp" />

</body>
</html>
