package com.fashionstore.dao;

import com.fashionstore.model.Cart;

public interface CartDAO {

    boolean createCart(Cart cart);

    Cart getCartByUserId(int userId);

    Cart getCartByCartId(int cartId);

    boolean updateCart(Cart cart);

    boolean deleteCartByUserId(int userId);

    boolean deleteCartByCartId(int cartId);
}