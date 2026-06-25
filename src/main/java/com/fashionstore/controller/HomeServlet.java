package com.fashionstore.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.fashionstore.model.ProductDTO;
import com.fashionstore.model.Product;
import com.fashionstore.dao.ProductDAO;
import com.fashionstore.daoimpl.ProductDAOImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Product> products = productDAO.getActiveProducts();
        List<ProductDTO> featuredProducts = new ArrayList<>();
        
        double multiplier = 60.0;

        for (Product p : products) {
            double priceValue = p.getDiscountPercent() * multiplier;
            String priceStr = String.format("%.0f", priceValue);
            String oldPriceStr = String.format("%.0f", priceValue * 1.4);
            
            String badge = "NEW";
            String badgeClass = "";
            boolean isOffer = false;

            if (p.getProductId() % 5 == 0 || priceValue < 400) {
                badge = "DEAL";
                badgeClass = "sale";
                isOffer = true;
            }

            String rawImg = p.getImageUrl();
            if (rawImg == null || rawImg.trim().isEmpty()) {
                rawImg = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500&q=80";
            } else if (!rawImg.startsWith("http")) {
                rawImg = request.getContextPath() + "/" + rawImg;
            }

            String img = p.getImageUrl();
            if (img == null || img.trim().isEmpty()) {
                img = "url('https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500&q=80') center/cover";
            } else if (!img.startsWith("url") && !img.startsWith("http")) {
                img = "url('" + request.getContextPath() + "/" + img + "') center/cover";
            } else if (img.startsWith("http")) {
                img = "url('" + img + "') center/cover";
            }

            featuredProducts.add(new ProductDTO(
                p.getProductId(),
                p.getProductName(),
                p.getDescription(), 
                priceStr, 
                oldPriceStr,
                badge,
                badgeClass,
                img,
                p.getCategoryId(),
                isOffer,
                "Product",
                p.getStock(),
                rawImg
            ));
            
            if (featuredProducts.size() >= 8) break;
        }

        if (featuredProducts.isEmpty()) {
            featuredProducts.add(new ProductDTO(31, "Men Casual Shirt", "Premium cotton casual shirt for men", "600", "840", "NEW", "", "url('https://images.unsplash.com/photo-1596755094514-f87e32f85e23?w=500&q=80') center/cover", 1, false, "shirt", 50, "https://images.unsplash.com/photo-1596755094514-f87e32f85e23?w=500&q=80"));
            featuredProducts.add(new ProductDTO(34, "Men Cotton T-Shirt", "Soft cotton round neck t-shirt for men", "300", "420", "DEAL", "sale", "url('https://images.unsplash.com/photo-1519238263530-99abca96737c?w=500&q=80') center/cover", 1, true, "shirt", 80, "https://images.unsplash.com/photo-1519238263530-99abca96737c?w=500&q=80"));
        }

        request.setAttribute("featuredProducts", featuredProducts);
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}