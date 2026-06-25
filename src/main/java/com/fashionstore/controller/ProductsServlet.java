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

public class ProductsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String category = request.getParameter("category");
        String offer = request.getParameter("offer");
        String search = request.getParameter("search");
        String type = request.getParameter("type");
        String minPrice = request.getParameter("minPrice");
        String maxPrice = request.getParameter("maxPrice");

        List<Product> dbProducts;

        // If search term provided, use the dedicated search method
        if (search != null && !search.trim().isEmpty()) {
            dbProducts = productDAO.searchProductsByName(search.trim());
        } else {
            dbProducts = productDAO.getActiveProducts();
        }
        List<ProductDTO> allProducts = new ArrayList<>();
        
        double multiplier = 60.0;

        for (Product p : dbProducts) {
            double priceValue = p.getDiscountPercent() * multiplier;
            String priceStr = String.format("%.0f", priceValue);
            String oldPriceStr = String.format("%.0f", priceValue * 1.5);
            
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


            allProducts.add(new ProductDTO(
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
                p.getDescription().toLowerCase().contains("shirt") ? "shirt" : 
                p.getDescription().toLowerCase().contains("shoe") ? "shoe" : "accessory",
                p.getStock(),
                rawImg
            ));
        }

        if (allProducts.isEmpty()) {
            allProducts.add(new ProductDTO(31, "Men Casual Shirt", "Premium cotton casual shirt for men", "600", "840", "NEW", "", "url('https://images.unsplash.com/photo-1596755094514-f87e32f85e23?w=500&q=80') center/cover", 1, false, "shirt", 50, "https://images.unsplash.com/photo-1596755094514-f87e32f85e23?w=500&q=80"));
            allProducts.add(new ProductDTO(34, "Men Cotton T-Shirt", "Soft cotton round neck t-shirt for men", "300", "420", "DEAL", "sale", "url('https://images.unsplash.com/photo-1519238263530-99abca96737c?w=500&q=80') center/cover", 1, true, "shirt", 80, "https://images.unsplash.com/photo-1519238263530-99abca96737c?w=500&q=80"));
        }

        List<ProductDTO> filtered = new ArrayList<>();
        for (ProductDTO p : allProducts) {
            boolean match = true;
            if (category != null && !category.isEmpty()) {
                if (p.getCategoryId() != Integer.parseInt(category)) match = false;
            }
            if (offer != null && offer.equals("true")) {
                if (!p.isOffer()) match = false;
            }
            if (type != null && !type.isEmpty()) {
                if (!p.getType().equals(type)) match = false;
            }
            if (minPrice != null && !minPrice.isEmpty()) {
                if (Double.parseDouble(p.getPrice()) < Double.parseDouble(minPrice)) match = false;
            }
            if (maxPrice != null && !maxPrice.isEmpty()) {
                if (Double.parseDouble(p.getPrice()) > Double.parseDouble(maxPrice)) match = false;
            }
            if (search != null && !search.trim().isEmpty()) {
                String term = search.toLowerCase().trim();
                if (!p.getTitle().toLowerCase().contains(term) && !p.getDesc().toLowerCase().contains(term)) match = false;
            }
            
            if (match) filtered.add(p);
        }

        String sort = request.getParameter("sort");
        if ("low".equals(sort)) {
            filtered.sort((p1, p2) -> Double.compare(Double.parseDouble(p1.getPrice()), Double.parseDouble(p2.getPrice())));
        } else if ("high".equals(sort)) {
            filtered.sort((p1, p2) -> Double.compare(Double.parseDouble(p2.getPrice()), Double.parseDouble(p1.getPrice())));
        }

        request.setAttribute("productsList", filtered);
        request.setAttribute("category", category);
        request.setAttribute("offer", offer);
        request.setAttribute("type", type);
        request.setAttribute("minPrice", minPrice);
        request.setAttribute("maxPrice", maxPrice);
        request.setAttribute("sort", sort);
        request.setAttribute("search", search);

        request.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(request, response);
    }
}
