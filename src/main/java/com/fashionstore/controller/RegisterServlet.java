package com.fashionstore.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.fashionstore.dao.UserDAO;
import com.fashionstore.daoimpl.UserDAOImpl;
import com.fashionstore.model.User;

public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // If user is already logged in, redirect to home
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedInUser") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/register.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String gender = request.getParameter("gender");
        String address = request.getParameter("address");

        // Basic validation
        if (fullName == null || fullName.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            phone == null || phone.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            confirmPassword == null || confirmPassword.trim().isEmpty() ||
            gender == null || gender.trim().isEmpty()) {

            request.setAttribute("errorMessage", "Please fill in all required fields.");
            preserveFormData(request, fullName, email, phone, gender, address);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp")
                   .forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Passwords do not match.");
            preserveFormData(request, fullName, email, phone, gender, address);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp")
                   .forward(request, response);
            return;
        }

        if (password.length() < 6) {
            request.setAttribute("errorMessage", "Password must be at least 6 characters.");
            preserveFormData(request, fullName, email, phone, gender, address);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp")
                   .forward(request, response);
            return;
        }

        if (userDAO.isEmailExists(email.trim())) {
            request.setAttribute("errorMessage", "An account with this email already exists.");
            preserveFormData(request, fullName, email, phone, gender, address);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp")
                   .forward(request, response);
            return;
        }

        User newUser = new User(
            fullName.trim(),
            email.trim(),
            phone.trim(),
            password.trim(),
            gender.trim(),
            address != null ? address.trim() : ""
        );

        boolean registered = userDAO.addUser(newUser);

        if (registered) {
            // Auto-login after registration
            User loggedInUser = userDAO.loginUser(email.trim(), password.trim());
            if (loggedInUser != null) {
                HttpSession session = request.getSession();
                session.setAttribute("loggedInUser", loggedInUser);
                session.setAttribute("userId", loggedInUser.getUserId());
                session.setAttribute("userName", loggedInUser.getFullName());
                
                // Save any anonymous session cart items to the new user's DB cart
                java.util.List<com.fashionstore.model.SessionCartItem> sessionCart = (java.util.List<com.fashionstore.model.SessionCartItem>) session.getAttribute("cart");
                if (sessionCart != null && !sessionCart.isEmpty()) {
                    com.fashionstore.util.DBCartSync.saveCart(loggedInUser.getUserId(), sessionCart);
                }
            }
            response.sendRedirect(request.getContextPath() + "/home");
        } else {
            request.setAttribute("errorMessage", "Registration failed. Please try again.");
            preserveFormData(request, fullName, email, phone, gender, address);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp")
                   .forward(request, response);
        }
    }

    private void preserveFormData(HttpServletRequest request, String fullName, String email,
                                   String phone, String gender, String address) {
        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);
        request.setAttribute("gender", gender);
        request.setAttribute("address", address);
    }
}
