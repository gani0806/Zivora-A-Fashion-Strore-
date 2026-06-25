<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Zivora - My Profile</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=2.2">
    <style>
        .profile-container { max-width: 800px; margin: 50px auto; padding: 0 20px; }
        .profile-header { display: flex; align-items: center; gap: 20px; margin-bottom: 40px; }
        .profile-avatar { width: 80px; height: 80px; background: #ff5a1f; color: #fff; font-size: 32px; font-weight: 800; display: flex; align-items: center; justify-content: center; border-radius: 50%; }
        .profile-header h1 { font-size: 28px; font-weight: 900; }
        .profile-header p { color: #666; font-size: 15px; }
        .profile-form { background: #fff; padding: 30px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); }
        .form-group { margin-bottom: 20px; }
        .form-group label { display: block; font-weight: 600; margin-bottom: 8px; font-size: 14px; }
        .form-group input, .form-group textarea { width: 100%; padding: 12px; border: 1px solid #ccc; border-radius: 8px; font-family: 'Inter', sans-serif; font-size: 15px; }
        .form-group input[readonly] { background: #f9f9f9; cursor: not-allowed; color: #888; }
        .btn-submit { background: #111; color: #fff; border: none; padding: 14px 30px; border-radius: 30px; font-weight: 700; font-size: 15px; cursor: pointer; transition: 0.3s; }
        .btn-submit:hover { background: #ff5a1f; }
        .alert { padding: 15px; border-radius: 8px; margin-bottom: 20px; font-weight: 600; }
        .alert-success { background: #e6f9e6; color: #2e7d32; }
        .alert-error { background: #fce4e4; color: #c62828; }
    </style>
</head>
<body>
    <jsp:include page="partials/navbar.jsp" />

    <main>
        <div class="profile-container">
            <div class="profile-header">
                <div class="profile-avatar">
                    ${loggedInUser.fullName.substring(0, 1).toUpperCase()}
                </div>
                <div>
                    <h1>My Profile</h1>
                    <p>Manage your account details and delivery address</p>
                </div>
            </div>

            <% if (request.getAttribute("successMessage") != null) { %>
                <div class="alert alert-success"><%= request.getAttribute("successMessage") %></div>
            <% } %>
            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-error"><%= request.getAttribute("errorMessage") %></div>
            <% } %>

            <div class="profile-form">
                <form action="${pageContext.request.contextPath}/profile" method="post">
                    <input type="hidden" name="action" value="updateProfile">
                    
                    <div class="form-group">
                        <label>Email Address</label>
                        <input type="email" value="${loggedInUser.email}" readonly>
                        <small style="color: #999; display: block; margin-top: 5px;">Email address cannot be changed.</small>
                    </div>

                    <div class="form-group">
                        <label>Full Name</label>
                        <input type="text" name="fullName" value="${loggedInUser.fullName}" required>
                    </div>

                    <div class="form-group">
                        <label>Phone Number</label>
                        <input type="text" name="phone" value="${loggedInUser.phone}" required>
                    </div>

                    <div class="form-group">
                        <label>Delivery Address</label>
                        <textarea name="address" rows="4" required>${loggedInUser.address}</textarea>
                    </div>

                    <button type="submit" class="btn-submit">Save Changes</button>
                </form>
            </div>
        </div>
    </main>

    <jsp:include page="partials/footer.jsp" />
</body>
</html>
