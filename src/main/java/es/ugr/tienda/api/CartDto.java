package es.ugr.tienda.api;

import es.ugr.tienda.cart.Cart;
import es.ugr.tienda.cart.CartItem;

import java.math.BigDecimal;
import java.util.List;


public record CartDto(List<CartItem> items, int itemCount, BigDecimal total) {

    public static CartDto of(Cart cart) {
        return new CartDto(cart.getItems(), cart.getItemCount(), cart.getTotal());
    }
}
