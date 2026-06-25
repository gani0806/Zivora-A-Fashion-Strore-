<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.fashionstore.model.Product" %>
<%@ page import="com.fashionstore.model.ProductVariant" %>
<%@ page import="java.util.List" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Product Details</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/style.css">
    <style>
        .product-detail-container { max-width: 1200px; margin: 40px auto; padding: 0 7%; display: grid; grid-template-columns: 1fr 1.2fr; gap: 60px; }
        .product-image-side { position: sticky; top: 100px; }
        .main-img-box { width: 100%; aspect-ratio: 3/4; border-radius: 24px; overflow: hidden; background: #f8f8f8; }
        .main-img-box img, .main-img-box div { width: 100%; height: 100%; }

        .product-info-side { display: flex; flex-direction: column; }
        .brand-label { color: #ff5a1f; font-weight: 800; font-size: 13px; letter-spacing: 2px; margin-bottom: 10px; text-transform: uppercase; }
        .product-name { font-size: 38px; font-weight: 900; letter-spacing: -1.5px; line-height: 1.1; margin-bottom: 14px; }
        .price-box { display: flex; align-items: center; gap: 14px; margin-bottom: 28px; }
        .current-price { font-size: 30px; font-weight: 800; color: #111; }
        .old-price { font-size: 17px; color: #bbb; text-decoration: line-through; }

        .section-label { font-size: 13px; font-weight: 800; color: #111; margin-bottom: 12px; text-transform: uppercase; letter-spacing: 1px; }

        /* ===== SIZE BUTTONS ===== */
        .size-grid { display: flex; gap: 10px; margin-bottom: 30px; flex-wrap: wrap; }
        .size-btn {
            padding: 10px 20px;
            border: 2px solid #e0e0e0;
            border-radius: 10px;
            font-weight: 700;
            font-size: 14px;
            cursor: pointer;
            transition: all 0.2s ease;
            background: #fff;
            color: #333;
            text-align: center;
            min-width: 60px;
            font-family: 'Inter', sans-serif;
        }
        .size-btn:hover:not(.out-of-stock) { border-color: #ff5a1f; color: #ff5a1f; background: #fff8f5; }
        .size-btn.selected { background: #111; border-color: #111; color: #fff; }
        .size-btn .stock-count { display: block; font-size: 9px; font-weight: 600; margin-top: 3px; opacity: 0.7; }
        .size-btn.out-of-stock { opacity: 0.3; cursor: not-allowed; text-decoration: line-through; }
        .size-error { color: #e53e3e; font-size: 13px; font-weight: 600; margin-top: -20px; margin-bottom: 20px; display: none; }

        /* ===== QUANTITY SELECTOR ===== */
        .qty-row { display: flex; align-items: center; gap: 16px; margin-bottom: 28px; }
        .qty-label { font-size: 13px; font-weight: 800; color: #111; text-transform: uppercase; letter-spacing: 1px; }
        .qty-control { display: flex; align-items: center; border: 2px solid #e0e0e0; border-radius: 12px; overflow: hidden; }
        .qty-btn {
            background: #f8f8f8;
            border: none;
            width: 44px;
            height: 44px;
            font-size: 20px;
            font-weight: 700;
            cursor: pointer;
            color: #333;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: 0.2s;
            font-family: 'Inter', sans-serif;
        }
        .qty-btn:hover { background: #ff5a1f; color: #fff; }
        .qty-value { width: 52px; text-align: center; font-size: 18px; font-weight: 800; color: #111; border: none; outline: none; background: #fff; font-family: 'Inter', sans-serif; }

        .desc-box { line-height: 1.7; color: #666; font-size: 15px; margin-bottom: 30px; border-top: 1px solid #f0f0f0; padding-top: 22px; }
        .attribute-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; margin-bottom: 30px; }
        .attr-item b { display: block; font-size: 11px; color: #aaa; text-transform: uppercase; margin-bottom: 4px; letter-spacing: 0.5px; }
        .attr-item span { font-weight: 700; color: #333; font-size: 14px; }

        .add-btn {
            background: #111;
            color: #fff;
            border: none;
            padding: 18px;
            border-radius: 14px;
            font-size: 17px;
            font-weight: 800;
            cursor: pointer;
            transition: 0.3s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
            font-family: 'Inter', sans-serif;
            width: 100%;
        }
        .add-btn:hover { background: #ff5a1f; transform: translateY(-2px); box-shadow: 0 10px 25px rgba(255,90,31,0.25); }
        .add-btn:active { transform: translateY(0); }
    </style>
</head>
<body>
    <jsp:include page="partials/navbar.jsp" />

    <%
        Product p = (Product) request.getAttribute("product");
        List<ProductVariant> variants = (List<ProductVariant>) request.getAttribute("variants");
        double multiplier = 60.0;
        double currentPrice = p.getDiscountPercent() * multiplier;
        double oldPrice = currentPrice * 1.4;
    %>

    <main class="product-detail-container">
        <!-- Left: Image -->
        <div class="product-image-side">
            <div class="main-img-box">
                <%
                    String img = p.getImageUrl();
                    if (img != null && img.startsWith("assets")) {
                %>
                    <img src="<%= request.getContextPath() + "/" + img %>" alt="<%= p.getProductName() %>" style="width:100%; height:100%; object-fit:cover;">
                <% } else { %>
                    <div style="background: linear-gradient(135deg, #f0f0f0 0%, #d8d8d8 100%);"></div>
                <% } %>
            </div>
        </div>

        <!-- Right: Content -->
        <div class="product-info-side">
            <span class="brand-label">ZIVORA PREMIUM</span>
            <h1 class="product-name"><%= p.getProductName() %></h1>

            <div class="price-box">
                <span class="current-price">&#8377;<%= String.format("%.0f", currentPrice) %></span>
                <span class="old-price">&#8377;<%= String.format("%.0f", oldPrice) %></span>
            </div>

            <!-- SIZE SELECTION -->
            <div class="section-label">Select Size</div>
            <div class="size-grid" id="sizeGrid">
                <% if (variants != null && !variants.isEmpty()) {
                    for (ProductVariant v : variants) {
                        boolean outOfStock = v.getStockQuantity() <= 0;
                %>
                    <button type="button"
                            class="size-btn <%= outOfStock ? "out-of-stock" : "" %>"
                            data-size="<%= v.getSizeLabel() %>"
                            data-stock="<%= v.getStockQuantity() %>"
                            <%= outOfStock ? "disabled" : "" %>
                            onclick="selectSize(this)">
                        <%= v.getSizeLabel() %>
                        <span class="stock-count"><%= v.getStockQuantity() %> left</span>
                    </button>
                <% } } else { %>
                    <button type="button" class="size-btn selected" data-size="FREE" data-stock="100" onclick="selectSize(this)">
                        FREE SIZE
                        <span class="stock-count">In Stock</span>
                    </button>
                <% } %>
            </div>
            <div class="size-error" id="sizeError">⚠ Please select a size before adding to bag.</div>

            <!-- QUANTITY SELECTOR -->
            <div class="qty-row">
                <span class="qty-label">Quantity</span>
                <div class="qty-control">
                    <button type="button" class="qty-btn" id="qtyMinus" onclick="changeQty(-1)">−</button>
                    <input type="number" class="qty-value" id="qtyValue" value="1" min="1" max="10" readonly>
                    <button type="button" class="qty-btn" id="qtyPlus" onclick="changeQty(1)">+</button>
                </div>
            </div>

            <div class="section-label">Product Description</div>
            <div class="desc-box"><%= p.getDescription() %></div>

            <%
                String name = p.getProductName().toLowerCase();
                String material, fit, colors;

                // Determine Material
                if (name.contains("t-shirt") || name.contains("tshirt")) {
                    material = "100% Pure Cotton";
                } else if (name.contains("jeans")) {
                    material = "Premium Stretch Denim";
                } else if (name.contains("blazer")) {
                    material = "Polyester Blend";
                } else if (name.contains("shirt") && !name.contains("t-shirt")) {
                    material = "Cotton Poplin Fabric";
                } else if (name.contains("dress") || name.contains("frock")) {
                    material = "Chiffon & Polyester";
                } else if (name.contains("kurti")) {
                    material = "Rayon & Cotton Blend";
                } else if (name.contains("saree")) {
                    material = "Pure Silk / Georgette";
                } else if (name.contains("top")) {
                    material = "Lycra & Polyester";
                } else if (name.contains("shorts")) {
                    material = "Cotton Twill";
                } else if (name.contains("sneaker")) {
                    material = "Mesh & Rubber Sole";
                } else if (name.contains("sandal")) {
                    material = "Genuine Leather";
                } else if (name.contains("formal shoes")) {
                    material = "Full-Grain Leather";
                } else if (name.contains("shoes")) {
                    material = "Canvas & Synthetic";
                } else if (name.contains("belt")) {
                    material = "Genuine Leather";
                } else if (name.contains("watch")) {
                    material = "Stainless Steel";
                } else if (name.contains("sunglasses")) {
                    material = "Polycarbonate Lens";
                } else if (name.contains("wallet")) {
                    material = "Full-Grain Leather";
                } else {
                    material = "Premium Fabric";
                }

                // Determine Fit
                if (name.contains("blazer")) {
                    fit = "Tailored Fit";
                } else if (name.contains("jeans") || name.contains("top") || name.contains("t-shirt") || name.contains("tshirt")) {
                    fit = "Slim Fit";
                } else if (name.contains("saree")) {
                    fit = "Drape Style";
                } else if (name.contains("dress") || name.contains("frock")) {
                    fit = "Flared Fit";
                } else if (name.contains("belt") || name.contains("watch") || name.contains("sunglasses") || name.contains("wallet")) {
                    fit = "One Size";
                } else {
                    fit = "Regular Fit";
                }

                // Determine Colors for color swatches
                String[] colorList;
                String[] colorHex;
                if (name.contains("sunglasses")) {
                    colorList = new String[]{};
                    colorHex  = new String[]{};
                } else if (name.contains("belt") || name.contains("wallet") || name.contains("watch") || name.contains("analog watch") || name.contains("formal shoes")) {
                    colorList = new String[]{"Black", "Brown"};
                    colorHex  = new String[]{"#222222", "#5D4037"};
                } else if (name.contains("kids shoes")) {
                    colorList = new String[]{"Blue", "Pink", "White", "Red"};
                    colorHex  = new String[]{"#1a237e", "#ffc0cb", "#ffffff", "#e53935"};
                } else if (name.contains("shoes") || name.contains("sneaker")) {
                    colorList = new String[]{"Black", "Brown", "White", "Navy"};
                    colorHex  = new String[]{"#222222", "#5D4037", "#ffffff", "#1a237e"};
                } else if (name.contains("sandal")) {
                    colorList = new String[]{"Tan", "Black", "Gold", "Beige"};
                    colorHex  = new String[]{"#d2b48c", "#222222", "#ffd700", "#f5f5dc"};
                } else if (name.contains("blazer")) {
                    colorList = new String[]{"Navy", "Black", "Grey"};
                    colorHex  = new String[]{"#1a237e", "#222222", "#9e9e9e"};
                } else if ((name.contains("shirt") && !name.contains("t-shirt")) || name.contains("casual shirt")) {
                    colorList = new String[]{"White", "Navy", "Light Blue", "Olive"};
                    colorHex  = new String[]{"#ffffff", "#1a237e", "#add8e6", "#556b2f"};
                } else if (name.contains("t-shirt") || name.contains("tshirt")) {
                    colorList = new String[]{"Grey", "White", "Navy", "Red"};
                    colorHex  = new String[]{"#888888", "#ffffff", "#1a237e", "#c0392b"};
                } else if (name.contains("dress") || name.contains("frock")) {
                    colorList = new String[]{"Pink", "Lavender", "Yellow", "Mint"};
                    colorHex  = new String[]{"#ffb6c1", "#e6e6fa", "#ffff00", "#98ff98"};
                } else if (name.contains("top")) {
                    colorList = new String[]{"Rose", "White", "Teal", "Coral"};
                    colorHex  = new String[]{"#e91e8c", "#ffffff", "#009688", "#ff6b4a"};
                } else if (name.contains("kurti")) {
                    colorList = new String[]{"Yellow", "Maroon", "Teal", "Peach"};
                    colorHex  = new String[]{"#ffd700", "#800000", "#008080", "#ffdab9"};
                } else if (name.contains("saree")) {
                    colorList = new String[]{"Red", "Gold", "Green", "Blue"};
                    colorHex  = new String[]{"#c0392b", "#d4a017", "#27ae60", "#2980b9"};
                } else if (name.contains("jeans")) {
                    colorList = new String[]{"Blue", "Dark Blue", "Black", "Grey"};
                    colorHex  = new String[]{"#4a90d9", "#1a237e", "#222222", "#808080"};
                } else {
                    colorList = new String[]{"Black", "Grey", "White"};
                    colorHex  = new String[]{"#222222", "#9e9e9e", "#ffffff"};
                }
            %>

            <div class="attribute-grid">
                <div class="attr-item"><b>Material</b><span><%= material %></span></div>
                <div class="attr-item"><b>Fit</b><span><%= fit %></span></div>
            </div>

            <% if (colorList.length > 0) { %>
            <!-- COLOR SWATCHES -->
            <div class="section-label" style="margin-bottom: 12px;">Available Colors</div>
            <div style="display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 30px;">
                <% for (int ci = 0; ci < colorList.length; ci++) { %>
                <div style="display: flex; flex-direction: column; align-items: center; gap: 5px; cursor: pointer;"
                     onclick="selectColor(this, '<%= colorList[ci] %>')">
                    <div style="width: 34px; height: 34px; border-radius: 50%; background: <%= colorHex[ci] %>;
                                border: <%= ci == 0 ? "3px solid #ff5a1f" : "2px solid #ddd" %>; 
                                transform: <%= ci == 0 ? "scale(1.2)" : "scale(1)" %>; 
                                transition: 0.2s; box-shadow: 0 2px 6px rgba(0,0,0,0.1);"
                         class="color-swatch"></div>
                    <span style="font-size: 10px; color: #666; font-weight: 600;"><%= colorList[ci] %></span>
                </div>
                <% } %>
            </div>
            <input type="hidden" id="selectedColorInput" name="color" value="<%= colorList[0] %>">
            <% } else { %>
            <input type="hidden" id="selectedColorInput" name="color" value="Standard">
            <% } %>

            <div class="attribute-grid" style="margin-bottom: 30px;">
                <div class="attr-item"><b>SKU</b><span>ZV-<%= p.getProductId() %>-ZIVORA</span></div>
                <div class="attr-item"><b>Brand</b><span>Zivora Premium</span></div>
            </div>

            <form action="cart" method="post" id="addToCartForm">
                <input type="hidden" name="action" value="add">
                <input type="hidden" name="id" value="<%= p.getProductId() %>">
                <input type="hidden" name="title" value="<%= p.getProductName() %>">
                <input type="hidden" name="price" value="<%= String.format("%.0f", currentPrice) %>">
                <input type="hidden" name="image" value="<%= p.getImageUrl() != null && p.getImageUrl().startsWith("http") ? p.getImageUrl() : request.getContextPath() + "/" + p.getImageUrl() %>">
                <input type="hidden" name="size" id="selectedSizeInput" value="">
                <input type="hidden" name="quantity" id="selectedQtyInput" value="1">
                <button type="button" class="add-btn" onclick="submitToCart()">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                        <circle cx="9" cy="21" r="1"></circle><circle cx="20" cy="21" r="1"></circle>
                        <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
                    </svg>
                    Add to Bag
                </button>
            </form>
        </div>
    </main>

    <jsp:include page="partials/footer.jsp" />

    <script>
        // ===== COLOR SELECTION =====
        function selectColor(el, colorName) {
            document.querySelectorAll('.color-swatch').forEach(s => {
                s.style.border = '2px solid #ddd';
                s.style.transform = 'scale(1)';
            });
            var swatch = el.querySelector('.color-swatch');
            swatch.style.border = '3px solid #ff5a1f';
            swatch.style.transform = 'scale(1.2)';
            document.getElementById('selectedColorInput').value = colorName;
        }

        // ===== SIZE SELECTION =====
        function selectSize(btn) {
            if (btn.disabled) return;
            // Remove 'selected' from all
            document.querySelectorAll('.size-btn').forEach(b => b.classList.remove('selected'));
            // Add 'selected' to clicked
            btn.classList.add('selected');
            // Update hidden input
            document.getElementById('selectedSizeInput').value = btn.getAttribute('data-size');
            // Update max qty based on stock
            var stock = parseInt(btn.getAttribute('data-stock'));
            var maxQty = Math.min(stock, 10);
            document.getElementById('qtyValue').setAttribute('max', maxQty);
            // Clamp current value
            if (parseInt(document.getElementById('qtyValue').value) > maxQty) {
                document.getElementById('qtyValue').value = maxQty;
            }
            // Hide error if shown
            document.getElementById('sizeError').style.display = 'none';
        }

        // ===== QUANTITY CONTROL =====
        function changeQty(delta) {
            var input = document.getElementById('qtyValue');
            var current = parseInt(input.value) || 1;
            var min = 1;
            var max = parseInt(input.getAttribute('max')) || 10;
            var newVal = current + delta;
            if (newVal < min) newVal = min;
            if (newVal > max) newVal = max;
            input.value = newVal;
            document.getElementById('selectedQtyInput').value = newVal;
        }

        // ===== SUBMIT VALIDATION =====
        function submitToCart() {
            var selectedSize = document.getElementById('selectedSizeInput').value;
            if (!selectedSize) {
                document.getElementById('sizeError').style.display = 'block';
                document.getElementById('sizeGrid').scrollIntoView({ behavior: 'smooth', block: 'center' });
                return;
            }
            document.getElementById('selectedQtyInput').value = document.getElementById('qtyValue').value;
            document.getElementById('addToCartForm').submit();
        }

        // Auto-select first available size
        window.onload = function() {
            var firstAvailable = document.querySelector('.size-btn:not(.out-of-stock)');
            if (firstAvailable) selectSize(firstAvailable);
        };
    </script>
</body>
</html>
