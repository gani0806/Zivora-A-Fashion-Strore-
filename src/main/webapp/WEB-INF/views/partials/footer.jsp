<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<footer class="main-footer">
    <div class="footer-content">
        <div>
            <h2>ZIVORA<span>.</span></h2>
            <p>Modern fashion for men, women, kids, footwear and accessories.</p>
        </div>

        <div class="footer-links">
            <a href="<%= request.getContextPath() %>/">Home</a>
            <a href="<%= request.getContextPath() %>/products">Shop</a>
            <a href="<%= request.getContextPath() %>/cart">Cart</a>
            <a href="<%= request.getContextPath() %>/login">Login</a>
        </div>
    </div>

    <div class="footer-bottom">
        <p>© 2026 Zivora. All rights reserved.</p>
    </div>
</footer>

<%
    String toastMsg = (String) session.getAttribute("toastMsg");
    if (toastMsg != null) {
        session.removeAttribute("toastMsg");
%>
    <div id="toast-notification" style="position: fixed; bottom: 30px; right: 30px; background: #222; color: #fff; padding: 16px 24px; border-radius: 8px; font-weight: 600; box-shadow: 0 10px 25px rgba(0,0,0,0.2); z-index: 9999; transform: translateY(100px); opacity: 0; transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);">
        <div style="display: flex; align-items: center; gap: 12px; font-family: 'Inter', sans-serif; font-size: 15px;">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#4caf50" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">
                <polyline points="20 6 9 17 4 12"></polyline>
            </svg>
            <%= toastMsg %>
        </div>
    </div>
    <script>
        document.addEventListener("DOMContentLoaded", function() {
            var toast = document.getElementById("toast-notification");
            if (toast) {
                // Pop in
                setTimeout(function() {
                    toast.style.transform = "translateY(0)";
                    toast.style.opacity = "1";
                }, 100);
                
                // Pop out after 3 seconds
                setTimeout(function() {
                    toast.style.transform = "translateY(100px)";
                    toast.style.opacity = "0";
                }, 3000);
            }
        });
    </script>
<%
    }
%>