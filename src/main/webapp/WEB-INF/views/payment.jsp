<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Payment</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=2.1">
    <style>
        body { background: #f4f4f4; }
        .pay-wrap { max-width: 1100px; margin: 36px auto; padding: 0 20px; display: grid; grid-template-columns: 1.4fr 1fr; gap: 32px; }
        .card-box { background: #fff; border-radius: 14px; box-shadow: 0 4px 24px rgba(0,0,0,0.07); padding: 30px; margin-bottom: 20px; }
        .card-box h2 { font-size: 20px; font-weight: 800; margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 14px; }
        .steps { display: flex; align-items: center; gap: 0; margin-bottom: 28px; }
        .step { font-size: 13px; font-weight: 600; color: #aaa; }
        .step.active { color: #ff5a1f; }
        .step-sep { width: 32px; height: 2px; background: #eee; margin: 0 8px; }
        .step-sep.done { background: #ff5a1f; }

        /* Payment method tabs */
        .method-tabs { display: flex; flex-direction: column; gap: 10px; margin-bottom: 24px; }
        .method-tab { display: flex; align-items: center; gap: 14px; padding: 14px 18px; border: 2px solid #eee; border-radius: 10px; cursor: pointer; transition: 0.2s; }
        .method-tab:hover, .method-tab.selected { border-color: #ff5a1f; background: #fff8f5; }
        .method-tab input[type=radio] { accent-color: #ff5a1f; width: 18px; height: 18px; }
        .method-tab label { font-weight: 600; font-size: 15px; cursor: pointer; margin: 0; flex: 1; }
        .method-tab .tag { font-size: 11px; background: #e8f5e9; color: #2e7d32; padding: 2px 8px; border-radius: 20px; font-weight: 700; }

        /* Payment panels */
        .pay-panel { display: none; margin-top: 4px; }
        .pay-panel.active { display: block; }

        /* Form fields */
        .fg { margin-bottom: 18px; }
        .fg label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 6px; color: #444; }
        .fg input, .fg select { width: 100%; padding: 12px 14px; border: 1.5px solid #ddd; border-radius: 8px; font-family: 'Inter', sans-serif; font-size: 15px; transition: 0.2s; box-sizing: border-box; }
        .fg input:focus, .fg select:focus { border-color: #ff5a1f; outline: none; }
        .fg-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }

        /* Card Visual */
        .card-visual { background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%); border-radius: 16px; padding: 26px; color: #fff; margin-bottom: 24px; position: relative; overflow: hidden; }
        .card-visual::before { content: ''; position: absolute; top: -40px; right: -40px; width: 150px; height: 150px; border-radius: 50%; background: rgba(255,255,255,0.05); }
        .card-visual::after { content: ''; position: absolute; bottom: -50px; left: -30px; width: 180px; height: 180px; border-radius: 50%; background: rgba(255,255,255,0.04); }
        .card-chip { width: 42px; height: 32px; background: linear-gradient(135deg, #d4af37, #f5d371); border-radius: 6px; margin-bottom: 20px; }
        .card-number-display { font-size: 22px; font-weight: 700; letter-spacing: 3px; margin-bottom: 20px; font-family: monospace; }
        .card-bottom { display: flex; justify-content: space-between; }
        .card-label { font-size: 10px; color: rgba(255,255,255,0.6); text-transform: uppercase; letter-spacing: 1px; }
        .card-value { font-size: 14px; font-weight: 600; }

        /* UPI logos */
        .upi-logos { display: flex; gap: 12px; margin-bottom: 20px; flex-wrap: wrap; }
        .upi-logo { padding: 8px 16px; border: 1.5px solid #eee; border-radius: 8px; font-size: 13px; font-weight: 700; }
        .upi-logo.gpay { color: #1a73e8; }
        .upi-logo.phone { color: #5f259f; }
        .upi-logo.paytm { color: #00baf2; }
        .upi-logo.bhim { color: #d32f2f; }

        /* EMI calculator */
        .emi-result { background: #f0fdf4; border: 1.5px solid #a7f3d0; border-radius: 10px; padding: 14px 18px; margin: 16px 0; display: none; }
        .emi-result.show { display: block; }
        .emi-amount { font-size: 22px; font-weight: 800; color: #065f46; }
        .emi-note { font-size: 13px; color: #6b7280; margin-top: 4px; }

        /* COD panel */
        .cod-box { background: #fff8e1; border: 1.5px solid #ffc107; border-radius: 12px; padding: 20px; text-align: center; }
        .cod-icon { font-size: 48px; margin-bottom: 10px; }
        .cod-title { font-size: 17px; font-weight: 700; color: #e65100; margin-bottom: 6px; }
        .cod-desc { font-size: 14px; color: #666; }

        /* Spinner */
        .spinner-overlay { display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.6); z-index: 9999; justify-content: center; align-items: center; flex-direction: column; gap: 20px; }
        .spinner-overlay.show { display: flex; }
        .spinner { width: 60px; height: 60px; border: 5px solid rgba(255,255,255,0.2); border-top-color: #ff5a1f; border-radius: 50%; animation: spin 0.9s linear infinite; }
        @keyframes spin { to { transform: rotate(360deg); } }
        .spinner-text { color: #fff; font-size: 18px; font-weight: 600; }

        /* Pay button */
        .pay-btn { display: block; width: 100%; padding: 16px; background: #ff5a1f; color: #fff; border: none; border-radius: 10px; font-size: 17px; font-weight: 800; cursor: pointer; transition: 0.3s; margin-top: 10px; }
        .pay-btn:hover { background: #e04e15; transform: translateY(-1px); }
        .pay-btn:disabled { background: #ccc; cursor: not-allowed; transform: none; }

        /* Summary */
        .sum-row { display: flex; justify-content: space-between; margin-bottom: 12px; color: #555; font-size: 15px; }
        .sum-total { display: flex; justify-content: space-between; font-size: 20px; font-weight: 800; border-top: 1px solid #eee; padding-top: 16px; margin-top: 8px; }
        .sum-items { margin-bottom: 20px; }
        .sum-item { display: flex; gap: 12px; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
        .sum-item img { width: 50px; height: 60px; object-fit: cover; border-radius: 6px; background: #f5f5f5; }
        .sum-item-info { flex: 1; }
        .sum-item-name { font-size: 13px; font-weight: 600; }
        .sum-item-qty { font-size: 12px; color: #888; margin-top: 3px; }
        .sum-item-price { font-size: 14px; font-weight: 700; color: #111; }
        .addr-box { background: #fafafa; border-radius: 8px; padding: 14px; font-size: 13px; color: #444; line-height: 1.7; margin-bottom: 20px; }
        .addr-label { font-weight: 700; font-size: 12px; color: #888; text-transform: uppercase; letter-spacing: 1px; margin-bottom: 6px; }
        .secure-note { text-align: center; font-size: 12px; color: #aaa; margin-top: 12px; }

        @media(max-width: 768px) { .pay-wrap { grid-template-columns: 1fr; } }
    </style>
</head>
<body>
    <jsp:include page="partials/navbar.jsp" />

    <!-- Spinner overlay (for UPI/Card animation) -->
    <div class="spinner-overlay" id="spinnerOverlay">
        <div class="spinner"></div>
        <div class="spinner-text" id="spinnerText">Processing payment...</div>
    </div>

    <main>
        <!-- Progress steps -->
        <div style="max-width:1100px;margin:24px auto 0;padding:0 20px;">
            <div class="steps">
                <span class="step">Cart</span>
                <div class="step-sep done"></div>
                <span class="step">Address</span>
                <div class="step-sep done"></div>
                <span class="step active">Payment</span>
                <div class="step-sep"></div>
                <span class="step">Success</span>
            </div>
        </div>

        <div class="pay-wrap">
            <!-- LEFT: Payment panels -->
            <div>
                <div class="card-box">
                    <h2>Choose Payment Method</h2>

                    <!-- Method selector tabs -->
                    <div class="method-tabs">
                        <div class="method-tab" id="tab-cod" onclick="selectMethod('cod')">
                            <input type="radio" name="methodSelect" id="r-cod" value="cod">
                            <label for="r-cod">💵 Cash on Delivery</label>
                            <span class="tag">FREE</span>
                        </div>
                        <div class="method-tab" id="tab-card" onclick="selectMethod('card')">
                            <input type="radio" name="methodSelect" id="r-card" value="card">
                            <label for="r-card">💳 Credit / Debit Card</label>
                        </div>
                        <div class="method-tab" id="tab-upi" onclick="selectMethod('upi')">
                            <input type="radio" name="methodSelect" id="r-upi" value="upi">
                            <label for="r-upi">📱 UPI (GPay, PhonePe, Paytm)</label>
                        </div>
                        <div class="method-tab" id="tab-emi" onclick="selectMethod('emi')">
                            <input type="radio" name="methodSelect" id="r-emi" value="emi">
                            <label for="r-emi">🏦 EMI (No Cost EMI Available)</label>
                            <span class="tag">0% EMI</span>
                        </div>
                    </div>

                    <!-- ── COD PANEL ─────────────────────────────── -->
                    <div class="pay-panel" id="panel-cod">
                        <div class="cod-box">
                            <div class="cod-icon">🚚</div>
                            <div class="cod-title">Pay at your doorstep</div>
                            <div class="cod-desc">Your order will be delivered in 5–7 business days.<br>Pay <strong>₹<%= String.format("%.2f", request.getAttribute("total")) %></strong> in cash when it arrives.</div>
                        </div>
                        <form action="${pageContext.request.contextPath}/payment" method="post" id="form-cod">
                            <input type="hidden" name="paymentMethodFinal" value="Cash on Delivery">
                        </form>
                        <button class="pay-btn" style="margin-top:20px;background:#111;" onclick="submitForm('form-cod')">✅ Confirm Order</button>
                    </div>

                    <!-- ── CARD PANEL ─────────────────────────────── -->
                    <div class="pay-panel" id="panel-card">
                        <!-- Live card visual -->
                        <div class="card-visual">
                            <div class="card-chip"></div>
                            <div class="card-number-display" id="cardDisplay">•••• •••• •••• ••••</div>
                            <div class="card-bottom">
                                <div>
                                    <div class="card-label">Card Holder</div>
                                    <div class="card-value" id="cardNameDisplay">YOUR NAME</div>
                                </div>
                                <div>
                                    <div class="card-label">Expires</div>
                                    <div class="card-value" id="cardExpiryDisplay">MM/YY</div>
                                </div>
                            </div>
                        </div>
                        <form action="${pageContext.request.contextPath}/payment" method="post" id="form-card">
                            <input type="hidden" name="paymentMethodFinal" value="Credit/Debit Card">
                            <div class="fg">
                                <label>Card Number</label>
                                <input type="text" id="cardNumber" name="cardNumber" maxlength="19" placeholder="1234 5678 9012 3456" oninput="formatCard(this)" required>
                            </div>
                            <div class="fg">
                                <label>Cardholder Name</label>
                                <input type="text" name="cardName" id="cardName" placeholder="Name on card" oninput="document.getElementById('cardNameDisplay').textContent=this.value.toUpperCase()||'YOUR NAME'" required>
                            </div>
                            <div class="fg-row">
                                <div class="fg">
                                    <label>Expiry (MM/YY)</label>
                                    <input type="text" name="cardExpiry" id="cardExpiry" maxlength="5" placeholder="MM/YY" oninput="formatExpiry(this)" required>
                                </div>
                                <div class="fg">
                                    <label>CVV</label>
                                    <input type="password" name="cardCvv" maxlength="3" placeholder="•••" required>
                                </div>
                            </div>
                        </form>
                        <button class="pay-btn" onclick="spinThenSubmit('form-card', 'Verifying your card...')">
                            🔒 Pay ₹<%= String.format("%.2f", request.getAttribute("total")) %> Now
                        </button>
                    </div>

                    <!-- ── UPI PANEL ──────────────────────────────── -->
                    <div class="pay-panel" id="panel-upi">
                        <div class="upi-logos">
                            <div class="upi-logo gpay" onclick="fillUpi('yourname@okicici')" title="Google Pay">G Pay</div>
                            <div class="upi-logo phone" onclick="fillUpi('yourname@ybl')" title="PhonePe">PhonePe</div>
                            <div class="upi-logo paytm" onclick="fillUpi('yourname@paytm')" title="Paytm">Paytm</div>
                            <div class="upi-logo bhim" onclick="fillUpi('yourname@upi')" title="BHIM">BHIM</div>
                        </div>
                        <form action="${pageContext.request.contextPath}/payment" method="post" id="form-upi">
                            <input type="hidden" name="paymentMethodFinal" value="UPI">
                            <div class="fg">
                                <label>Enter UPI ID</label>
                                <input type="text" name="upiId" placeholder="yourname@upi  (e.g. john@okicici)" pattern=".+@.+" title="Enter a valid UPI ID (e.g. name@okaxis)" required>
                            </div>
                        </form>
                        <button class="pay-btn" onclick="spinThenSubmit('form-upi', 'Sending payment request...')">
                            📲 Send Payment Request — ₹<%= String.format("%.2f", request.getAttribute("total")) %>
                        </button>
                    </div>

                    <!-- ── EMI PANEL ──────────────────────────────── -->
                    <div class="pay-panel" id="panel-emi">
                        <form action="${pageContext.request.contextPath}/payment" method="post" id="form-emi">
                            <input type="hidden" name="paymentMethodFinal" value="EMI">
                            <div class="fg">
                                <label>Select Bank</label>
                                <select name="emiBank" id="emiBank" onchange="calcEmi()" required>
                                    <option value="">-- Select Bank --</option>
                                    <option value="HDFC">HDFC Bank</option>
                                    <option value="ICICI">ICICI Bank</option>
                                    <option value="SBI">State Bank of India</option>
                                    <option value="Axis">Axis Bank</option>
                                    <option value="Kotak">Kotak Mahindra Bank</option>
                                    <option value="Yes Bank">Yes Bank</option>
                                </select>
                            </div>
                            <div class="fg">
                                <label>Tenure</label>
                                <select name="emiTenure" id="emiTenure" onchange="calcEmi()" required>
                                    <option value="">-- Select Tenure --</option>
                                    <option value="3">3 Months</option>
                                    <option value="6">6 Months</option>
                                    <option value="9">9 Months</option>
                                    <option value="12">12 Months</option>
                                </select>
                            </div>
                            <!-- EMI result box -->
                            <div class="emi-result" id="emiResult">
                                <div class="emi-amount" id="emiAmountDisplay"></div>
                                <div class="emi-note" id="emiNoteDisplay"></div>
                            </div>
                            <!-- Card details for EMI -->
                            <h3 style="font-size:15px;font-weight:700;margin:20px 0 14px;color:#333;">Card Details</h3>
                            <div class="fg">
                                <label>Card Number</label>
                                <input type="text" name="emiCardNumber" maxlength="19" placeholder="1234 5678 9012 3456" oninput="formatCard(this)" required>
                            </div>
                            <div class="fg">
                                <label>Cardholder Name</label>
                                <input type="text" name="emiCardName" placeholder="Name on card" required>
                            </div>
                            <div class="fg-row">
                                <div class="fg">
                                    <label>Expiry (MM/YY)</label>
                                    <input type="text" name="emiCardExpiry" maxlength="5" placeholder="MM/YY" oninput="formatExpiry(this)" required>
                                </div>
                                <div class="fg">
                                    <label>CVV</label>
                                    <input type="password" name="emiCardCvv" maxlength="3" placeholder="•••" required>
                                </div>
                            </div>
                        </form>
                        <button class="pay-btn" onclick="spinThenSubmit('form-emi', 'Setting up your EMI...')">
                            🏦 Pay via EMI
                        </button>
                    </div>

                    <!-- Error message (if any) -->
                    <% if (request.getAttribute("errorMessage") != null) { %>
                    <div style="background:#fdecea;border:1.5px solid #f44336;border-radius:8px;padding:14px;margin-top:16px;color:#c62828;font-weight:600;">
                        ⚠️ <%= request.getAttribute("errorMessage") %>
                    </div>
                    <% } %>
                </div>
            </div>

            <!-- RIGHT: Order Summary -->
            <div>
                <div class="card-box" style="position:sticky;top:20px;">
                    <h2>Order Summary</h2>

                    <!-- Delivery address -->
                    <div class="addr-label">Delivering to</div>
                    <div class="addr-box">
                        <strong>${pendingFullName}</strong><br>
                        ${pendingAddress}
                    </div>

                    <!-- Cart items list -->
                    <% 
                        java.util.List<com.fashionstore.model.SessionCartItem> cartItems = 
                            (java.util.List<com.fashionstore.model.SessionCartItem>) session.getAttribute("cart");
                        if (cartItems != null) {
                            for (com.fashionstore.model.SessionCartItem ci : cartItems) {
                    %>
                    <div class="sum-item">
                        <img src="<%= ci.getImage() %>" 
                             alt="<%= ci.getTitle() %>"
                             onerror="this.style.background='#eee'"
                             style="width:50px;height:60px;object-fit:cover;border-radius:6px;background:#f5f5f5;">
                        <div class="sum-item-info">
                            <div class="sum-item-name"><%= ci.getTitle() %></div>
                            <div class="sum-item-qty">Qty: <%= ci.getQuantity() %></div>
                        </div>
                        <div class="sum-item-price">₹<%= String.format("%.2f", ci.getPrice() * ci.getQuantity()) %></div>
                    </div>
                    <% } } %>

                    <div style="margin-top:16px;">
                        <div class="sum-row"><span>Subtotal</span><span>₹<%= String.format("%.2f", request.getAttribute("subtotal")) %></span></div>
                        <div class="sum-row"><span>GST (18%)</span><span>₹<%= String.format("%.2f", request.getAttribute("tax")) %></span></div>
                        <div class="sum-row"><span>Delivery</span><span style="color:#2e7d32;font-weight:700;">FREE</span></div>
                        <div class="sum-total"><span>Total</span><span>₹<%= String.format("%.2f", request.getAttribute("total")) %></span></div>
                    </div>
                    <div class="secure-note">🔒 100% Secure Payments | SSL Encrypted</div>
                </div>
            </div>
        </div>
    </main>

    <jsp:include page="partials/footer.jsp" />

    <script>
        // ── Auto-select the method passed from CheckoutServlet ──────────────
        const preSelected = '<%= request.getAttribute("paymentMethod") != null ? request.getAttribute("paymentMethod") : "" %>';
        window.onload = function () {
            if (preSelected.includes("Cash")) selectMethod('cod');
            else if (preSelected.includes("UPI") || preSelected.includes("Google") || preSelected.includes("Phone")) selectMethod('upi');
            else if (preSelected.includes("EMI")) selectMethod('emi');
            else selectMethod('card'); // default: card
        };

        function selectMethod(method) {
            // Highlight selected tab
            ['cod','card','upi','emi'].forEach(m => {
                document.getElementById('tab-' + m).classList.remove('selected');
                document.getElementById('panel-' + m).classList.remove('active');
                document.getElementById('r-' + m).checked = false;
            });
            document.getElementById('tab-' + method).classList.add('selected');
            document.getElementById('panel-' + method).classList.add('active');
            document.getElementById('r-' + method).checked = true;
        }

        // ── Fill UPI ID when a logo button is clicked ─────────────────────
        function fillUpi(handle) {
            var input = document.querySelector('#form-upi input[name="upiId"]');
            if (input) {
                input.value = handle;
                input.focus();
            }
            // Highlight selected UPI logo
            document.querySelectorAll('.upi-logo').forEach(el => {
                el.style.borderColor = '#eee';
                el.style.background  = '#fff';
            });
            event.currentTarget.style.borderColor = '#ff5a1f';
            event.currentTarget.style.background  = '#fff8f5';
        }

        // ── Card number formatting (spaces every 4 digits) ──────────────────
        function formatCard(input) {
            let v = input.value.replace(/\D/g, '').substring(0, 16);
            input.value = v.replace(/(.{4})/g, '$1 ').trim();
            const disp = document.getElementById('cardDisplay');
            if (disp) disp.textContent = (input.value || '•••• •••• •••• ••••').padEnd(19, '•').replace(/[^•\d ]/g,'•');
        }

        // ── Expiry formatting (MM/YY) ────────────────────────────────────────
        function formatExpiry(input) {
            let v = input.value.replace(/\D/g, '').substring(0, 4);
            if (v.length >= 2) v = v.substring(0,2) + '/' + v.substring(2);
            input.value = v;
            const disp = document.getElementById('cardExpiryDisplay');
            if (disp) disp.textContent = input.value || 'MM/YY';
        }

        // ── EMI calculator ───────────────────────────────────────────────────
        function calcEmi() {
            const bank   = document.getElementById('emiBank').value;
            const tenure = document.getElementById('emiTenure').value;
            const total  = parseFloat('<%= request.getAttribute("total") %>');
            const result = document.getElementById('emiResult');
            if (bank && tenure) {
                const monthly = (total / parseInt(tenure)).toFixed(2);
                document.getElementById('emiAmountDisplay').textContent = '₹' + monthly + '/month';
                document.getElementById('emiNoteDisplay').textContent   = tenure + ' easy instalments • ' + bank + ' • No Cost EMI';
                result.classList.add('show');
            } else {
                result.classList.remove('show');
            }
        }

        // ── Spinner + form submit ─────────────────────────────────────────────
        function spinThenSubmit(formId, msg) {
            const form = document.getElementById(formId);
            if (!form.checkValidity()) { form.reportValidity(); return; }
            document.getElementById('spinnerText').textContent = msg;
            document.getElementById('spinnerOverlay').classList.add('show');
            setTimeout(() => form.submit(), 2000);
        }

        function submitForm(formId) {
            document.getElementById(formId).submit();
        }
    </script>
</body>
</html>
