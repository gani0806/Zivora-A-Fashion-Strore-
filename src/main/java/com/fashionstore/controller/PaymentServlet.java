package com.fashionstore.controller;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.fashionstore.dao.OrderDAO;
import com.fashionstore.dao.OrderItemDAO;
import com.fashionstore.daoimpl.OrderDAOImpl;
import com.fashionstore.daoimpl.OrderItemDAOImpl;
import com.fashionstore.model.Order;
import com.fashionstore.model.OrderItem;
import com.fashionstore.model.SessionCartItem;
import com.fashionstore.model.User;

public class PaymentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private OrderDAO     orderDAO;
    private OrderItemDAO orderItemDAO;

    @Override
    public void init() throws ServletException {
        orderDAO     = new OrderDAOImpl();
        orderItemDAO = new OrderItemDAOImpl();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET — show the payment form (payment.jsp)
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Must be logged in
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Must have come through checkout (pending values must exist in session)
        String paymentMethod = (String) session.getAttribute("pendingPaymentMethod");
        String address       = (String) session.getAttribute("pendingAddress");

        if (paymentMethod == null || address == null) {
            // Someone hit /payment directly without going through checkout
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }

        // Cart must not be empty
        List<SessionCartItem> cart = (List<SessionCartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        // Pass totals and pending info to the JSP
        request.setAttribute("paymentMethod", paymentMethod);
        request.setAttribute("pendingAddress", address);
        request.setAttribute("pendingFullName", session.getAttribute("pendingFullName"));
        request.setAttribute("subtotal", session.getAttribute("pendingSubtotal"));
        request.setAttribute("tax",      session.getAttribute("pendingTax"));
        request.setAttribute("total",    session.getAttribute("pendingTotal"));

        request.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(request, response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST — process the payment, save order + items to DB, go to success page
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Security checks
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User   user          = (User)   session.getAttribute("loggedInUser");
        String paymentMethod = (String) session.getAttribute("pendingPaymentMethod");
        String address       = (String) session.getAttribute("pendingAddress");

        if (paymentMethod == null || address == null) {
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }

        List<SessionCartItem> cart = (List<SessionCartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        // ── Calculate total ──────────────────────────────────────────────────
        double subtotal = 0;
        for (SessionCartItem item : cart) {
            subtotal += item.getPrice() * item.getQuantity();
        }
        double total = subtotal + (subtotal * 0.18);

        // ── Determine payment status based on method ──────────────────────────
        // COD stays "Pending" until delivery; online methods are "Paid" now
        String paymentStatus = "Cash on Delivery".equals(paymentMethod) ? "Pending" : "Paid";
        String orderStatus   = "Processing";

        // ── Build the Order object ────────────────────────────────────────────
        // For EMI, append bank + tenure info to the payment method string
        String finalPaymentMethod = paymentMethod;
        if ("EMI".equals(paymentMethod)) {
            String bank   = request.getParameter("emiBank");
            String tenure = request.getParameter("emiTenure");
            if (bank != null && tenure != null) {
                finalPaymentMethod = "EMI - " + bank + " (" + tenure + " months)";
            }
        }

        Order order = new Order(
            user.getUserId(),
            new java.sql.Timestamp(System.currentTimeMillis()),
            total,
            orderStatus,
            finalPaymentMethod,
            address
        );

        // ── Save Order to DB — get real generated order_id ────────────────────
        int orderId = orderDAO.placeOrderAndGetId(order);

        if (orderId == -1) {
            // DB save failed — go back with an error
            request.setAttribute("errorMessage", "Order could not be placed. Please try again.");
            request.setAttribute("paymentMethod", paymentMethod);
            request.setAttribute("pendingAddress", address);
            request.setAttribute("pendingFullName", session.getAttribute("pendingFullName"));
            request.setAttribute("subtotal", session.getAttribute("pendingSubtotal"));
            request.setAttribute("tax",      session.getAttribute("pendingTax"));
            request.setAttribute("total",    session.getAttribute("pendingTotal"));
            request.getRequestDispatcher("/WEB-INF/views/payment.jsp").forward(request, response);
            return;
        }

        // ── Save each cart item as an OrderItem in DB ─────────────────────────
        for (SessionCartItem cartItem : cart) {
            try {
                int variantId = Integer.parseInt(cartItem.getId());
                OrderItem orderItem = new OrderItem(
                    orderId,
                    variantId,
                    cartItem.getQuantity(),
                    cartItem.getPrice()
                );
                orderItemDAO.addOrderItem(orderItem);
            } catch (NumberFormatException e) {
                // Skip items whose ID can't be parsed to int
                e.printStackTrace();
            }
        }

        // ── Clean up session ──────────────────────────────────────────────────
        session.setAttribute("cart",                 null);
        session.setAttribute("pendingAddress",       null);
        session.setAttribute("pendingFullName",      null);
        session.setAttribute("pendingPaymentMethod", null);
        session.setAttribute("pendingSubtotal",      null);
        session.setAttribute("pendingTax",           null);
        session.setAttribute("pendingTotal",         null);

        // ── Forward to success page with real order ID ────────────────────────
        request.setAttribute("orderId",       orderId);
        request.setAttribute("paymentMethod", finalPaymentMethod);
        request.setAttribute("paymentStatus", paymentStatus);
        request.setAttribute("totalAmount",   total);
        request.getRequestDispatcher("/WEB-INF/views/order-success.jsp").forward(request, response);
    }
}
