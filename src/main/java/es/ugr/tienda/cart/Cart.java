package es.ugr.tienda.cart;

import es.ugr.tienda.model.Product;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;


@Component
@SessionScope
public class Cart implements Serializable {

    public static final int MAX_QUANTITY = 99;

    /** Clave: id del producto. LinkedHashMap mantiene el orden en que se añadieron. */
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    /** Añade un producto; si ya estaba, suma la cantidad (máximo 99). */
    public void add(Product product, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1");
        }
        CartItem item = items.get(product.getId());
        if (item == null) {
            items.put(product.getId(), new CartItem(product.getId(), product.getName(),
                    product.getPrice(), Math.min(quantity, MAX_QUANTITY)));
        } else {
            item.setQuantity(Math.min(item.getQuantity() + quantity, MAX_QUANTITY));
        }
    }

    /** Cambia la cantidad de una línea; con 0 o menos la elimina. */
    public void updateQuantity(Long productId, int quantity) {
        if (quantity <= 0) {
            remove(productId);
            return;
        }
        CartItem item = items.get(productId);
        if (item != null) {
            item.setQuantity(Math.min(quantity, MAX_QUANTITY));
        }
    }

    public void remove(Long productId) {
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return List.copyOf(items.values());
    }

    public int getItemCount() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public BigDecimal getTotal() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
