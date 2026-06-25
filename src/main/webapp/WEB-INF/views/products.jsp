<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Shop</title>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/style.css?v=2.2">
    <link rel="stylesheet" href="assets/css/products.css?v=2.1">
</head>
<body>

    <jsp:include page="partials/navbar.jsp" />

    <main>
        <section class="products-hero">
            <div class="products-hero-content">
                <h1>Our Collection</h1>
                <p>Discover premium fashion for every occasion</p>
            </div>
        </section>

        <section class="products-section">
            <div class="products-container">

                <!-- Filters sidebar -->
                <aside class="filters-sidebar">
                    <h3>Categories</h3>
                    <ul class="filter-list">
                        <% String catStr = (String) request.getAttribute("category"); %>
                        <li><a href="products" class="filter-link <%= catStr == null ? "active" : "" %>">All Products</a></li>
                        <li><a href="products?category=1" class="filter-link <%= "1".equals(catStr) ? "active" : "" %>">Men</a></li>
                        <li><a href="products?category=2" class="filter-link <%= "2".equals(catStr) ? "active" : "" %>">Women</a></li>
                        <li><a href="products?category=3" class="filter-link <%= "3".equals(catStr) ? "active" : "" %>">Kids</a></li>
                    </ul>

                    <% 
                        String minP = (String) request.getAttribute("minPrice");
                        String maxP = (String) request.getAttribute("maxPrice");
                        String typeStr = (String) request.getAttribute("type");
                        String catParam = catStr != null ? "?category=" + catStr + "&" : "?";
                    %>
                    <h3>Price Range</h3>
                    <ul class="filter-list">
                        <li><a href="products<%=catParam%>maxPrice=500" class="filter-link <%= "500".equals(maxP) && minP == null ? "active" : "" %>">Under &#8377;500</a></li>
                        <li><a href="products<%=catParam%>minPrice=500&maxPrice=1000" class="filter-link <%= "500".equals(minP) && "1000".equals(maxP) ? "active" : "" %>">&#8377;500 - &#8377;1000</a></li>
                        <li><a href="products<%=catParam%>minPrice=1000&maxPrice=2000" class="filter-link <%= "1000".equals(minP) && "2000".equals(maxP) ? "active" : "" %>">&#8377;1000 - &#8377;2000</a></li>
                        <li><a href="products<%=catParam%>minPrice=2000" class="filter-link <%= "2000".equals(minP) && maxP == null ? "active" : "" %>">Above &#8377;2000</a></li>
                    </ul>
                </aside>

                <!-- Products grid -->
                <div class="products-grid-area">
                    <div class="products-toolbar">
                        <p class="results-count">Showing all products</p>
                        <select class="sort-dropdown" onchange="updateSort(this.value)">
                            <option value="newest" <%= "newest".equals(request.getAttribute("sort")) || request.getAttribute("sort") == null ? "selected" : "" %>>Sort by: Newest</option>
                            <option value="low" <%= "low".equals(request.getAttribute("sort")) ? "selected" : "" %>>Price: Low to High</option>
                            <option value="high" <%= "high".equals(request.getAttribute("sort")) ? "selected" : "" %>>Price: High to Low</option>
                        </select>
                        <script>
                            function updateSort(val) {
                                const url = new URL(window.location.href);
                                url.searchParams.set('sort', val);
                                window.location.href = url.toString();
                            }
                        </script>
                    </div>

                    <div class="products-grid">
                        <%@ page import="java.util.List" %>
                        <%@ page import="com.fashionstore.model.ProductDTO" %>
                        <%
                            List<ProductDTO> pList = (List<ProductDTO>) request.getAttribute("productsList");
                            if (pList != null && !pList.isEmpty()) {
                                for (ProductDTO p : pList) {
                        %>
                        <div class="product-card-shop">
                            <a href="product?id=<%= p.getId() %>" style="display: block;">
                                <div class="product-img-shop" style="background: <%= p.getGradient() %>;">
                                    <span class="shop-badge <%= p.getBadgeClass() %>"><%= p.getBadge() %></span>
                                </div>
                            </a>
                            <div class="product-details-shop">
                                <a href="product?id=<%= p.getId() %>"><h3><%= p.getTitle() %></h3></a>
                                <p style="color: #666; display: block; margin-bottom: 8px; font-size: 13px; min-height: 36px;"><%= p.getDesc() %></p>
                                <div style="font-size: 11px; color: #ff5a1f; font-weight: 800; margin-bottom: 12px; background: #fff8f5; display: inline-block; padding: 1px 8px; border-radius: 4px; border: 1px solid #ffe8db;">
                                    In Stock: <%= p.getStock() %> items
                                </div>
                                <div class="shop-price-row">
                                    <span class="shop-price">&#8377;<%= p.getPrice() %></span>
                                    <span class="shop-old-price">&#8377;<%= p.getOldPrice() %></span>
                                </div>
                                <form action="cart" method="post">
                                    <input type="hidden" name="action" value="add">
                                    <input type="hidden" name="id" value="<%= p.getId() %>">
                                    <input type="hidden" name="title" value="<%= p.getTitle() %>">
                                    <input type="hidden" name="price" value="<%= p.getPrice() %>">
                                    <input type="hidden" name="image" value="<%= p.getRawImageUrl() %>">
                                    <button type="submit" class="add-to-cart-btn" style="width: 100%; border: none; cursor: pointer;">Add to Cart</button>
                                </form>
                            </div>
                        </div>
                        <%
                                }
                            } else {
                        %>
                        <div style="grid-column: 1 / -1; text-align: center; padding: 40px; color: #888;">
                            <h3>No products found for this category.</h3>
                            <p>Try clearing filters to see all products.</p>
                        </div>
                        <%
                            }
                        %>
                    </div>
                </div>

            </div>
        </section>
    </main>

    <jsp:include page="partials/footer.jsp" />

</body>
</html>
