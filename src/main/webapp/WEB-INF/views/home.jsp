<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Modern Fashion Store</title>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/style.css?v=2.2">
    <link rel="stylesheet" href="assets/css/home.css?v=2.1">
</head>
<body>

    <jsp:include page="partials/navbar.jsp" />

    <main>

        <!-- ============ HERO SECTION ============ -->
        <section class="home-hero">

            <div class="hero-left">

                <div class="hero-mini-card">
                    <div class="hero-mini-img">
                        <div class="hero-mini-placeholder">
                            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="#ff5a1f" stroke-width="1.5">
                                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
                            </svg>
                        </div>
                    </div>
                    <p>
                        Premium quality menswear<br>
                        crafted for everyday style.
                    </p>
                </div>

                <p class="hero-tag">NEW SEASON COLLECTION</p>

                <h1 class="hero-title">
                    SPRING <br>
                    CLOTHINGS
                </h1>

                <p class="hero-desc">
                    Upgrade your wardrobe with modern clothing, footwear and accessories.
                    Explore fresh styles for men, women and kids.
                </p>

                <div class="hero-buttons">
                    <a href="products" class="primary-btn">Shop Now</a>
                    <a href="products" class="secondary-btn">Explore</a>
                </div>

            </div>

            <div class="hero-right">

                <div class="hero-main-img">
                    <img
                        src="https://t3.ftcdn.net/jpg/02/68/13/54/360_F_268135441_84CAPyHLubXtElfn9mFr6k8m1hZ1haQg.jpg"
                        alt="Zivora Fashion Model"
                        style="width:100%; height:100%; object-fit:cover; border-radius: 20px;"
                    >
                </div>

                <div class="hero-black-card">
                    <h3>
                        QUALITY <br>
                        FASHION WEAR
                    </h3>
                    <a href="products" class="hero-arrow">
                        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                            <line x1="5" y1="12" x2="19" y2="12"></line>
                            <polyline points="12 5 19 12 12 19"></polyline>
                        </svg>
                    </a>
                </div>

            </div>

        </section>

        <!-- ============ CATEGORY STRIP ============ -->
        <section class="category-strip">
            <a href="products?category=1">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path><circle cx="12" cy="7" r="4"></circle></svg>
                MEN
            </a>
            <a href="products?category=2">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path><circle cx="12" cy="7" r="4"></circle></svg>
                WOMEN
            </a>
            <a href="products?category=3">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M23 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg>
                KIDS
            </a>
            <a href="products?type=shirt">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="3" width="20" height="18" rx="2"></rect><path d="M8 21V7"></path><path d="M16 21V11"></path></svg>
                SHIRTS
            </a>
            <a href="products?category=4">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M2 12h2m16 0h2M6.34 6.34l1.42 1.42M16.24 16.24l1.42 1.42M12 2v2m0 16v2M6.34 17.66l1.42-1.42M16.24 7.76l1.42-1.42"></path></svg>
                SHOES
            </a>
            <a href="products?category=5">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><circle cx="12" cy="12" r="3"></circle></svg>
                ACCESSORIES
            </a>
            <a href="products?offer=true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="20 12 20 22 4 22 4 12"></polyline><rect x="2" y="7" width="20" height="5"></rect><line x1="12" y1="22" x2="12" y2="7"></line><path d="M12 7H7.5a2.5 2.5 0 0 1 0-5C11 2 12 7 12 7z"></path><path d="M12 7h4.5a2.5 2.5 0 0 0 0-5C13 2 12 7 12 7z"></path></svg>
                OFFERS
            </a>
        </section>

        <!-- ============ FEATURED PRODUCTS ============ -->
        <section class="featured-section">

            <div class="section-heading">
                <div>
                    <h2>New Arrivals</h2>
                    <p class="section-subtitle">Fresh styles inspired by modern fashion.</p>
                </div>
                <a href="products" class="view-all-link">
                    View All
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                        <line x1="5" y1="12" x2="19" y2="12"></line>
                        <polyline points="12 5 19 12 12 19"></polyline>
                    </svg>
                </a>
            </div>

            <div class="featured-grid">
                <%@ page import="java.util.List" %>
                <%@ page import="com.fashionstore.model.ProductDTO" %>
                <%
                    List<ProductDTO> featured = (List<ProductDTO>) request.getAttribute("featuredProducts");
                    if (featured != null && !featured.isEmpty()) {
                        for (ProductDTO p : featured) {
                %>
                <a href="product?id=<%= p.getId() %>" class="feature-card">
                    <div class="feature-card-img">
                        <div class="feature-placeholder" style="background: <%= p.getGradient() %>">
                        </div>
                        <% if (p.getBadge() != null && !p.getBadge().isEmpty()) { %>
                            <span class="card-badge <%= p.getBadgeClass() %>"><%= p.getBadge() %></span>
                        <% } %>
                    </div>
                    <div class="feature-info">
                        <h3><%= p.getTitle() %></h3>
                        <p style="color: #666; display: block; margin-bottom: 10px; font-size: 14px; line-height: 1.4;"><%= p.getDesc() %></p>
                        <div style="font-size: 12px; color: #ff5a1f; font-weight: 800; margin-bottom: 12px; background: #fff8f5; display: inline-block; padding: 2px 10px; border-radius: 20px;">
                            Stock: <%= p.getStock() %> available
                        </div>
                        <div class="feature-price">
                            <span class="price">&#8377;<%= p.getPrice() %></span>
                            <span class="old-price">&#8377;<%= p.getOldPrice() %></span>
                        </div>
                    </div>
                </a>
                <%
                        }
                    } else {
                %>
                <!-- Fallback to static if DB is empty for now -->
                <a href="products" class="feature-card">
                    <div class="feature-card-img">
                        <div class="feature-placeholder" style="background: url('https://images.unsplash.com/photo-1596755094514-f87e32f85e23?w=500&q=80') center/cover;">
                        </div>
                        <span class="card-badge">NEW</span>
                    </div>
                    <div class="feature-info">
                        <h3>No Products Found</h3>
                        <p>Check back later for new arrivals.</p>
                    </div>
                </a>
                <% } %>
            </div>

        </section>

        <!-- ============ PROMO BANNER ============ -->
        <section class="promo-banner">
            <div class="promo-content">
                <span class="promo-badge">LIMITED TIME</span>
                <h2>Up to 50% Off</h2>
                <p>Don't miss out on our biggest sale of the season. Premium fashion at unbeatable prices.</p>
                <a href="products?offer=true" class="primary-btn">Shop Offers</a>
            </div>
            <div class="promo-decoration">
                <div class="promo-circle promo-circle-1"></div>
                <div class="promo-circle promo-circle-2"></div>
                <div class="promo-circle promo-circle-3"></div>
            </div>
        </section>

        <!-- ============ WHY ZIVORA ============ -->
        <section class="why-section">
            <div class="section-heading centered">
                <h2>Why Choose Zivora</h2>
                <p class="section-subtitle">We deliver excellence in every thread</p>
            </div>
            <div class="why-grid">
                <div class="why-card">
                    <div class="why-icon">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <rect x="1" y="3" width="15" height="13"></rect>
                            <polygon points="16 8 20 8 23 11 23 16 16 16 16 8"></polygon>
                            <circle cx="5.5" cy="18.5" r="2.5"></circle>
                            <circle cx="18.5" cy="18.5" r="2.5"></circle>
                        </svg>
                    </div>
                    <h3>Free Shipping</h3>
                    <p>Free delivery on orders above &#8377;999</p>
                </div>
                <div class="why-card">
                    <div class="why-icon">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <polyline points="23 4 23 10 17 10"></polyline>
                            <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"></path>
                        </svg>
                    </div>
                    <h3>Easy Returns</h3>
                    <p>15-day hassle-free return policy</p>
                </div>
                <div class="why-card">
                    <div class="why-icon">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
                        </svg>
                    </div>
                    <h3>Secure Payment</h3>
                    <p>100% secure checkout experience</p>
                </div>
                <div class="why-card">
                    <div class="why-icon">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path></svg>
                    </div>
                    <h3>24/7 Support</h3>
                    <p>Dedicated customer support team</p>
                    <a href="tel:+18001234567" style="display: inline-block; margin-top: 10px; font-weight: 800; color: #ff5a1f;">+1-800-123-4567</a>
                </div>
            </div>
        </section>

    </main>

    <jsp:include page="partials/footer.jsp" />

</body>
</html>