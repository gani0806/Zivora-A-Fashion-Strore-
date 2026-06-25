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
import com.fashionstore.model.User;

public class OrdersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private OrderDAO     orderDAO;
    private OrderItemDAO orderItemDAO;

    @Override
    public void init() throws ServletException {
        orderDAO     = new OrderDAOImpl();
        orderItemDAO = new OrderItemDAOImpl();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET — load all orders for the logged-in user from DB
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        // Fetch orders from DB
        List<Order> orders = orderDAO.getOrdersByUserId(user.getUserId());

        // For each order, load its items from DB and wrap them together
        java.util.List<OrderWithDetails> ordersWithDetails = new java.util.ArrayList<>();
        for (Order order : orders) {
            List<OrderItem> items = orderItemDAO.getOrderItemsByOrderId(order.getOrderId());
            ordersWithDetails.add(new OrderWithDetails(order, items));
        }

        request.setAttribute("ordersWithDetails", ordersWithDetails);
        request.getRequestDispatcher("/WEB-INF/views/orders.jsp").forward(request, response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST — cancel an order (updates DB)
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if ("cancel".equals(action)) {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            orderDAO.cancelOrder(orderId); // updates status to 'Cancelled' in DB
        }
        response.sendRedirect(request.getContextPath() + "/orders");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Inner helper class: wraps an Order with its DB-loaded items
    // ─────────────────────────────────────────────────────────────────────────
    public static class OrderWithDetails {
        public final Order           order;
        public final List<OrderItem> items;

        public OrderWithDetails(Order order, List<OrderItem> items) {
            this.order = order;
            this.items = items;
        }
    }
}
