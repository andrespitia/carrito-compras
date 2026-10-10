package es.ugr.tienda.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


public record CartItemRequest(
        @NotNull(message = "productId es obligatorio") Long productId,
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        @Max(value = 99, message = "La cantidad máxima es 99") int quantity) {
}
