<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Order Confirmed!</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=2.1">
    <style>
        body { background: #f4f4f4; }
        .success-wrap { max-width: 620px; margin: 60px auto; padding: 0 20px; }

        /* Animated checkmark card */
        .success-card { background: #fff; border-radius: 20px; box-shadow: 0 10px 40px rgba(0,0,0,0.08); padding: 50px 40px; text-align: center; }
        .check-circle { width: 90px; height: 90px; background: linear-gradient(135deg, #00c853, #69f0ae); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 28px; animation: popIn 0.5s cubic-bezier(0.175,0.885,0.32,1.275); }
        @keyframes popIn { from { transform: scale(0); opacity:0; } to { transform: scale(1); opacity:1; } }
        .check-circle svg { width: 44px; height: 44px; }

        .success-card h1 { font-size: 32px; font-weight: 900; color: #111; letter-spacing: -1px; margin-bottom: 10px; }
        .success-card .subtitle { font-size: 15px; color: #777; line-height: 1.6; margin-bottom: 32px; }

        /* Order details box */
        .details-box { background: #fafafa; border: 1.5px solid #eee; border-radius: 14px; padding: 24px; text-align: left; margin-bottom: 32px; }
        .detail-row { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
        .detail-row:last-child { border-bottom: none; }
        .detail-label { font-size: 13px; color: #888; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; }
        .detail-value { font-size: 15px; font-weight: 700; color: #111; }

        /* Payment status badge */
        .badge { display: inline-block; padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 700; }
        .badge-paid { background: #e6f9e6; color: #2e7d32; }
        .badge-pending { background: #fff3e0; color: #e65100; }

        /* Action buttons */
        .btn-row { display: flex; gap: 12px; justify-content: center; flex-wrap: wrap; }
        .btn-primary { background: #ff5a1f; color: #fff; padding: 14px 32px; border-radius: 30px; font-weight: 700; text-decoration: none; font-size: 15px; transition: 0.3s; display: inline-block; }
        .btn-primary:hover { background: #e04e15; transform: translateY(-2px); }
        .btn-secondary { background: #fff; color: #111; padding: 14px 32px; border-radius: 30px; font-weight: 700; text-decoration: none; font-size: 15px; transition: 0.3s; border: 2px solid #111; display: inline-block; }
        .btn-secondary:hover { background: #111; color: #fff; }

        .confetti-note { font-size: 13px; color: #aaa; margin-top: 24px; }
    </style>
</head>
<body>
    <jsp:include page="partials/navbar.jsp" />

    <main>
        <div class="success-wrap">
            <div class="success-card">

                <!-- Animated checkmark -->
                <div class="check-circle">
                    <svg viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="3"
                         stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="20 6 9 17 4 12"></polyline>
                    </svg>
                </div>

                <h1>Order Confirmed! 🎉</h1>
                <p class="subtitle">
                    Thank you for shopping with <strong>Zivora</strong>.<br>
                    Your order has been placed and is being processed.
                </p>

                <!-- Real order details from PaymentServlet -->
                <div class="details-box">
                    <div class="detail-row">
                        <span class="detail-label">Order ID</span>
                        <span class="detail-value">#ZIV-<%= request.getAttribute("orderId") %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Payment Method</span>
                        <span class="detail-value"><%= request.getAttribute("paymentMethod") %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Payment Status</span>
                        <%
                            String pStatus = (String) request.getAttribute("paymentStatus");
                            String badgeClass = "Paid".equals(pStatus) ? "badge-paid" : "badge-pending";
                        %>
                        <span class="badge <%= badgeClass %>"><%= pStatus %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Amount</span>
                        <span class="detail-value">
                            &#8377;
                            <%
                                Object amt = request.getAttribute("totalAmount");
                                if (amt != null) {
                                    out.print(String.format("%.2f", (Double) amt));
                                } else {
                                    out.print("—");
                                }
                            %>
                        </span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Order Status</span>
                        <span class="detail-value" style="color:#ff5a1f;">Processing</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Estimated Delivery</span>
                        <span class="detail-value">5 – 7 Business Days</span>
                    </div>
                </div>

                <!-- Action buttons -->
                <div class="btn-row">
                    <a href="${pageContext.request.contextPath}/orders" class="btn-secondary">📦 View My Orders</a>
                    <a href="${pageContext.request.contextPath}/home" class="btn-primary">Continue Shopping →</a>
                </div>

                <p class="confetti-note">A confirmation will be reflected in your orders page.</p>
            </div>
        </div>
    </main>

    <jsp:include page="partials/footer.jsp" />
</body>
</html>
