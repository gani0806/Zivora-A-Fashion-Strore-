package com.fashionstore.controller;

import java.io.IOException;
import java.util.List;
import com.fashionstore.model.Product;
import com.fashionstore.model.ProductVariant;
import com.fashionstore.daoimpl.ProductDAOImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ProductDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private ProductDAOImpl productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect("products");
            return;
        }

        try {
            int productId = Integer.parseInt(idStr);
            Product product = productDAO.getProductById(productId);
            
            if (product == null) {
                response.sendRedirect("products");
                return;
            }

            List<ProductVariant> variants = productDAO.getVariantsByProductId(productId);
            
            request.setAttribute("product", product);
            request.setAttribute("variants", variants);
            
            request.getRequestDispatcher("/WEB-INF/views/product-detail.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendRedirect("products");
        }
    }
}
