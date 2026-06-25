<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - Forgot Password</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
</head>
<body>

    <div class="auth-container" style="justify-content: center; background: linear-gradient(135deg, #111111 0%, #1a1a2e 50%, #0f3460 100%);">
        <!-- FORM PANEL -->
        <div class="auth-form-panel" style="max-width: 500px; width: 100%; border-radius: 20px; max-height: 90vh; box-shadow: 0 20px 40px rgba(0,0,0,0.3);">
            <div class="form-wrapper">
                <div class="mobile-logo" style="display: block; text-align: center; margin-bottom: 20px;">
                    <a href="${pageContext.request.contextPath}/" style="font-size: 32px;">Zivora<span style="color:#ff5a1f;">.</span></a>
                </div>

                <div class="form-header" style="text-align: center;">
                    <h2>Reset Password</h2>
                    <p>Enter your email and a new password</p>
                </div>

                <% String error = (String) request.getAttribute("errorMessage"); %>
                <% if (error != null) { %>
                    <div class="alert alert-error">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <circle cx="12" cy="12" r="10"></circle>
                            <line x1="15" y1="9" x2="9" y2="15"></line>
                            <line x1="9" y1="9" x2="15" y2="15"></line>
                        </svg>
                        <span><%= error %></span>
                    </div>
                <% } %>
                
                <% String success = (String) request.getAttribute("successMessage"); %>
                <% if (success != null) { %>
                    <div class="alert alert-success" style="background: #f0fdf4; color: #16a34a; border: 1px solid #bbf7d0;">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                            <polyline points="22 4 12 14.01 9 11.01"></polyline>
                        </svg>
                        <span><%= success %></span>
                    </div>
                <% } %>

                <form action="${pageContext.request.contextPath}/forgot-password" method="POST" class="auth-form" id="forgotPwdForm">

                    <div class="input-group">
                        <label for="email">Email Address *</label>
                        <div class="input-wrapper">
                            <svg class="input-icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
                                <polyline points="22,6 12,13 2,6"></polyline>
                            </svg>
                            <input type="email" id="email" name="email" placeholder="you@example.com"
                                   value="<%= request.getAttribute("email") != null ? request.getAttribute("email") : "" %>" required>
                        </div>
                    </div>

                    <div class="input-group">
                        <label for="newPassword">New Password *</label>
                        <div class="input-wrapper">
                            <svg class="input-icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                            </svg>
                            <input type="password" id="newPassword" name="newPassword" placeholder="Min 6 characters" required minlength="6">
                            <button type="button" class="toggle-password" onclick="togglePassword('newPassword', this)">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                    <circle cx="12" cy="12" r="3"></circle>
                                </svg>
                            </button>
                        </div>
                    </div>

                    <div class="input-group">
                        <label for="confirmPassword">Confirm Password *</label>
                        <div class="input-wrapper">
                            <svg class="input-icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                            </svg>
                            <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Re-enter password" required minlength="6">
                            <button type="button" class="toggle-password" onclick="togglePassword('confirmPassword', this)">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                    <circle cx="12" cy="12" r="3"></circle>
                                </svg>
                            </button>
                        </div>
                    </div>

                    <button type="submit" class="auth-submit-btn">
                        <span>Reset Password</span>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M2.5 2v6h6M2.66 15.57a10 10 0 1 0 .57-8.38l-5.67-2.9"></path>
                        </svg>
                    </button>

                </form>

                <div class="auth-divider">
                    <span>OR</span>
                </div>

                <div class="auth-switch">
                    <p>Remember your password? <a href="${pageContext.request.contextPath}/login">Sign In</a></p>
                </div>

            </div>
        </div>

    </div>

    <script>
        function togglePassword(fieldId, btn) {
            const field = document.getElementById(fieldId);
            if (field.type === 'password') {
                field.type = 'text';
                btn.classList.add('active');
            } else {
                field.type = 'password';
                btn.classList.remove('active');
            }
        }
    </script>

</body>
</html>
