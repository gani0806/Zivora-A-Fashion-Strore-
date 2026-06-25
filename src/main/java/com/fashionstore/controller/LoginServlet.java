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

public class LoginServlet extends HttpServlet {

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

        request.getRequestDispatcher("/WEB-INF/views/login.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please enter both email and password.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                   .forward(request, response);
            return;
        }

        User user = userDAO.loginUser(email.trim(), password.trim());

        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("loggedInUser", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getFullName());
            
            // Load and merge cart from DB
            java.util.List<com.fashionstore.model.SessionCartItem> sessionCart = (java.util.List<com.fashionstore.model.SessionCartItem>) session.getAttribute("cart");
            java.util.List<com.fashionstore.model.SessionCartItem> dbCart = com.fashionstore.util.DBCartSync.loadCart(user.getUserId());
            
            if (sessionCart != null && !sessionCart.isEmpty()) {
                // Merge session items into dbCart
                for (com.fashionstore.model.SessionCartItem sItem : sessionCart) {
                    boolean exists = false;
                    for (com.fashionstore.model.SessionCartItem dbItem : dbCart) {
                        if (dbItem.getId().equals(sItem.getId())) {
                            dbItem.setQuantity(dbItem.getQuantity() + sItem.getQuantity());
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        dbCart.add(sItem);
                    }
                }
                // Save the merged cart back to DB
                com.fashionstore.util.DBCartSync.saveCart(user.getUserId(), dbCart);
            }
            session.setAttribute("cart", dbCart);

            response.sendRedirect(request.getContextPath() + "/home");
        } else {
            request.setAttribute("errorMessage", "Invalid email or password.");
            request.setAttribute("email", email);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                   .forward(request, response);
        }
    }
}
