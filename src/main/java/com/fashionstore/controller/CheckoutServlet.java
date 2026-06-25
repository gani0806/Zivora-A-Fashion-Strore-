package com.fashionstore.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import com.fashionstore.model.SessionCartItem;

public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        List<SessionCartItem> cart = (List<SessionCartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        double subtotal = 0;
        for (SessionCartItem item : cart) {
            subtotal += item.getPrice() * item.getQuantity();
        }
        double tax = subtotal * 0.18;
        double total = subtotal + tax;

        request.setAttribute("subtotal", subtotal);
        request.setAttribute("tax", tax);
        request.setAttribute("total", total);

        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Read address fields
        String fullName = request.getParameter("fullName");
        String address  = request.getParameter("address1");
        if (request.getParameter("address2") != null && !request.getParameter("address2").trim().isEmpty()) {
            address += ", " + request.getParameter("address2").trim();
        }

        // Read chosen payment method
        String paymentMethod = request.getParameter("paymentMethod");

        // Calculate totals from cart (so PaymentServlet can show them)
        List<SessionCartItem> cart = (List<SessionCartItem>) session.getAttribute("cart");
        double subtotal = 0;
        if (cart != null) {
            for (SessionCartItem item : cart) {
                subtotal += item.getPrice() * item.getQuantity();
            }
        }
        double tax   = subtotal * 0.18;
        double total = subtotal + tax;

        // Store everything in session — PaymentServlet will read these
        session.setAttribute("pendingFullName",      fullName);
        session.setAttribute("pendingAddress",       address);
        session.setAttribute("pendingPaymentMethod", paymentMethod);
        session.setAttribute("pendingSubtotal",      subtotal);
        session.setAttribute("pendingTax",           tax);
        session.setAttribute("pendingTotal",         total);

        // Redirect to PaymentServlet (GET) — shows the payment form
        response.sendRedirect(request.getContextPath() + "/payment");
    }
}
