<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<header class="main-navbar">
    <div class="nav-logo">
        <a href="home">Zivora<span>.</span></a>
    </div>

    <div class="nav-center">
        <nav class="nav-menu">
            <a href="home">Home</a>
            <a href="products">Shop</a>
            <a href="products?category=1">Men</a>
            <a href="products?category=2">Women</a>
            <a href="products?category=3">Kids</a>
            <a href="products?offer=true">Offers</a>
        </nav>
        
        <div class="nav-search">
            <form action="products" method="get">
                <input type="text" name="search" placeholder="Search products..." value="<%= request.getParameter("search") != null ? request.getParameter("search") : "" %>">
                <button type="submit" aria-label="Search">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"></circle><line x1="21" y1="21" x2="16.65" y2="16.65"></line></svg>
                </button>
            </form>
        </div>
    </div>

    <div class="nav-actions">
        <a href="cart" class="cart-link">Cart</a>
        <%
            Object loggedInUser = session.getAttribute("loggedInUser");
            if (loggedInUser != null) {
                String userName = (String) session.getAttribute("userName");
        %>
            <div style="position: relative; display: inline-block; padding-right: 15px;">
                <a href="profile" style="font-weight: 700; color: #ff5a1f;">Hi, <%= userName != null ? userName.split(" ")[0] : "User" %></a>
            </div>
            <a href="orders" class="cart-link" style="margin-right: 15px;">My Orders</a>
            <a href="logout" class="login-link logout-link">Logout</a>
        <%
            } else {
        %>
            <a href="login" class="login-link">Login</a>
        <%
            }
        %>
    </div>
</header>