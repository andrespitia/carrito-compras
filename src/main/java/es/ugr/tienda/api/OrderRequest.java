package es.ugr.tienda.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Cuerpo de POST /api/orders: {"items":[{"productId":2,"quantity":2}, ...]} */
public record OrderRequest(
        @NotEmpty(message = "El pedido no tiene productos")
        List<@Valid Item> items) {

    public record Item(
            @NotNull(message = "Falta el id del producto") Long productId,
            @Min(value = 1, message = "La cantidad mínima es 1") int quantity) {
    }
}
