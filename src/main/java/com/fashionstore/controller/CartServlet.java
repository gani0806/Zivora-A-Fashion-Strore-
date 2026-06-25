package com.fashionstore.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.model.SessionCartItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class CartServlet extends HttpServlet {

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
        if (cart == null) cart = new ArrayList<>();

        double subtotal = 0;
        for (SessionCartItem item : cart) {
            subtotal += item.getPrice() * item.getQuantity();
        }

        double tax = subtotal * 0.18; // 18% tax
        double total = subtotal + tax;

        request.setAttribute("cartItems", cart);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("tax", tax);
        request.setAttribute("total", total);

        request.getRequestDispatcher("/WEB-INF/views/cart.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        if (session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        List<SessionCartItem> cart = (List<SessionCartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }

        String action = request.getParameter("action");
        String id = request.getParameter("id");

        if ("add".equals(action)) {
            String title = request.getParameter("title");
            String priceParam = request.getParameter("price");
            String image = request.getParameter("image");
            String qtyParam = request.getParameter("quantity");
            
            double price = (priceParam != null) ? Double.parseDouble(priceParam) : 0.0;
            int quantityToAdd = (qtyParam != null) ? Integer.parseInt(qtyParam) : 1;

            boolean found = false;
            for (SessionCartItem item : cart) {
                if (item.getId().equals(id)) {
                    item.setQuantity(item.getQuantity() + quantityToAdd);
                    found = true;
                    break;
                }
            }
            if (!found) {
                cart.add(new SessionCartItem(id, title, price, image, quantityToAdd));
            }
            session.setAttribute("toastMsg", "Added " + quantityToAdd + " item(s) to Cart!");
            
            // Sync with database if user is logged in
            if (session.getAttribute("userId") != null) {
                int userId = (Integer) session.getAttribute("userId");
                com.fashionstore.util.DBCartSync.saveCart(userId, cart);
            }
            
            response.sendRedirect(request.getHeader("referer")); // stay on same page
            return;
        } else if ("increment".equals(action)) {
            for (SessionCartItem item : cart) {
                if (item.getId().equals(id)) {
                    item.setQuantity(item.getQuantity() + 1);
                    break;
                }
            }
        } else if ("decrement".equals(action)) {
            for (int i = 0; i < cart.size(); i++) {
                SessionCartItem item = cart.get(i);
                if (item.getId().equals(id)) {
                    if (item.getQuantity() > 1) {
                        item.setQuantity(item.getQuantity() - 1);
                    } else {
                        cart.remove(i);
                    }
                    break;
                }
            }
        } else if ("remove".equals(action)) {
            cart.removeIf(item -> item.getId().equals(id));
        } else if ("update".equals(action)) {
            String qtyParam = request.getParameter("quantity");
            if (qtyParam != null) {
                int newQty = Integer.parseInt(qtyParam);
                for (SessionCartItem item : cart) {
                    if (item.getId().equals(id)) {
                        if (newQty > 0) {
                            item.setQuantity(newQty);
                        } else {
                            cart.remove(item);
                        }
                        break;
                    }
                }
            }
        }

        // Sync with database if user is logged in
        if (session.getAttribute("userId") != null) {
            int userId = (Integer) session.getAttribute("userId");
            com.fashionstore.util.DBCartSync.saveCart(userId, cart);
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }
}
