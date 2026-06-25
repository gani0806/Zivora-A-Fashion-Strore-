package com.fashionstore.dao;

import java.util.List;
import com.fashionstore.model.CartItem;

public interface CartItemDAO {

    boolean addCartItem(CartItem cartItem);

    CartItem getCartItemById(int cartItemId);

    CartItem getCartItemByCartIdAndVariantId(int cartId, int productVariantId);

    List<CartItem> getCartItemsByCartId(int cartId);

    boolean updateCartItemQuantity(int cartItemId, int quantity);

    boolean increaseCartItemQuantity(int cartItemId, int quantity);

    boolean deleteCartItem(int cartItemId);

    boolean deleteCartItemsByCartId(int cartId);

    double getCartTotalAmount(int cartId);

    int getCartItemCount(int cartId);
}