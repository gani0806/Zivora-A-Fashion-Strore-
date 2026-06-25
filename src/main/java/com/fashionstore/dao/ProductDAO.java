package com.fashionstore.dao;

import java.util.List;
import com.fashionstore.model.Product;

public interface ProductDAO {

    boolean addProduct(Product product);

    Product getProductById(int productId);

    List<Product> getAllProducts();

    List<Product> getActiveProducts();

    List<Product> getProductsByCategoryId(int categoryId);

    List<Product> searchProductsByName(String keyword);

    List<Product> filterProductsByCategory(int categoryId);

    List<Product> filterProductsByPriceRange(double minPrice, double maxPrice);

    List<Product> filterProductsByDiscount(double minDiscount);

    List<Product> filterProductsByCategoryAndPrice(int categoryId, double minPrice, double maxPrice);

    List<Product> filterProductsByCategoryPriceAndDiscount(int categoryId, double minPrice, double maxPrice, double minDiscount);

    List<Product> sortProductsByPriceLowToHigh();

    List<Product> sortProductsByPriceHighToLow();

    List<Product> sortProductsByNewest();

    boolean updateProduct(Product product);

    boolean updateProductStatus(int productId, boolean active);

    boolean deleteProduct(int productId);
}