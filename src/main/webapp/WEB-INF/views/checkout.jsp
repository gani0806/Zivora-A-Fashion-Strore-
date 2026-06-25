<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Checkout</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/style.css?v=2.1">
    <style>
        .checkout-container { max-width: 1200px; margin: 40px auto; padding: 0 20px; display: grid; grid-template-columns: 1.5fr 1fr; gap: 40px; }
        .checkout-section { background: #fff; padding: 30px; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.05); margin-bottom: 20px; }
        .checkout-section h2 { font-size: 22px; font-weight: 800; margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 15px; }
        .form-group { margin-bottom: 20px; }
        .form-group label { display: block; font-weight: 600; margin-bottom: 8px; font-size: 14px; }
        .form-group input, .form-group textarea { width: 100%; padding: 12px; border: 1px solid #ccc; border-radius: 8px; font-family: 'Inter', sans-serif; }
        .payment-method { display: flex; align-items: center; gap: 12px; padding: 15px; border: 1px solid #eee; border-radius: 8px; margin-bottom: 10px; cursor: pointer; transition: 0.2s; }
        .payment-method:hover { border-color: #ff5a1f; background: #fff8f5; }
        .payment-method input { width: 20px; height: 20px; accent-color: #ff5a1f; }
        .payment-method label { font-weight: 600; cursor: pointer; margin: 0; width: 100%; }
        .summary-row { display: flex; justify-content: space-between; margin-bottom: 15px; color: #555; }
        .summary-total { display: flex; justify-content: space-between; font-size: 24px; font-weight: 800; border-top: 1px solid #eee; padding-top: 20px; margin-top: 10px; margin-bottom: 30px; }
        .place-order-btn { display: block; width: 100%; text-align: center; background: #111; color: #fff; padding: 16px; border: none; border-radius: 8px; font-size: 18px; font-weight: 700; cursor: pointer; transition: 0.3s; }
        .place-order-btn:hover { background: #ff5a1f; }
    </style>
</head>
<body>
    <jsp:include page="partials/navbar.jsp" />

    <main>
        <div class="checkout-container">
            <!-- Left Side: Forms -->
            <div>
                <form action="checkout" method="post" id="checkoutForm">
                    <div class="checkout-section">
                        <h2>Delivery Address</h2>
                        <div class="form-group">
                            <label>Full Name</label>
                            <input type="text" name="fullName" required placeholder="John Doe" value="${loggedInUser.fullName}">
                        </div>
                        <div class="form-group">
                            <label>Address Line 1</label>
                            <input type="text" name="address1" required placeholder="123 Street Name" value="${loggedInUser.address}">
                        </div>
                        <div class="form-group">
                            <label>Address Line 2 (Optional)</label>
                            <input type="text" name="address2" placeholder="Apt, Suite, Unit, Building, Floor, etc.">
                        </div>
                    </div>

                    <div class="checkout-section">
                        <h2>Payment Method</h2>
                        <div class="payment-method">
                            <input type="radio" id="card" name="paymentMethod" value="Credit/Debit Card" required>
                            <label for="card">Credit / Debit Card</label>
                        </div>
                        <div class="payment-method">
                            <input type="radio" id="upi" name="paymentMethod" value="UPI">
                            <label for="upi">UPI (Google Pay, PhonePe, Paytm)</label>
                        </div>
                        <div class="payment-method">
                            <input type="radio" id="netbanking" name="paymentMethod" value="Net Banking">
                            <label for="netbanking">Net Banking</label>
                        </div>
                        <div class="payment-method">
                            <input type="radio" id="cod" name="paymentMethod" value="Cash on Delivery">
                            <label for="cod">Cash on Delivery (COD)</label>
                        </div>
                    </div>
                </form>
            </div>

            <!-- Right Side: Summary -->
            <div>
                <div class="checkout-section" style="position: sticky; top: 20px;">
                    <h2>Order Summary</h2>
                    <div class="summary-row">
                        <span>Subtotal</span>
                        <span>&#8377;<%= String.format("%.2f", request.getAttribute("subtotal")) %></span>
                    </div>
                    <div class="summary-row">
                        <span>Estimated Tax (18%)</span>
                        <span>&#8377;<%= String.format("%.2f", request.getAttribute("tax")) %></span>
                    </div>
                    <div class="summary-total">
                        <span>Total to Pay</span>
                        <span>&#8377;<%= String.format("%.2f", request.getAttribute("total")) %></span>
                    </div>
                    <button type="submit" form="checkoutForm" class="place-order-btn">Proceed to Payment →</button>
                    <p style="text-align: center; font-size: 13px; color: #888; margin-top: 15px;">By placing your order, you agree to our Terms & Conditions.</p>
                </div>
            </div>
        </div>
    </main>

    <jsp:include page="partials/footer.jsp" />
</body>
</html>
