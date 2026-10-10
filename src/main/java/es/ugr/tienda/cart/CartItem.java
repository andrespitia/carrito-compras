package es.ugr.tienda.cart;

import java.io.Serializable;
import java.math.BigDecimal;


public class CartItem implements Serializable {

    private final Long id;
    private final String name;
    private final BigDecimal price;
    private int quantity;

    public CartItem(Long id, String name, BigDecimal price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
