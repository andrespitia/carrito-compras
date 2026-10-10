package es.ugr.tienda.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;


public record QuantityRequest(
        @Min(value = 0, message = "La cantidad no puede ser negativa")
        @Max(value = 99, message = "La cantidad máxima es 99") int quantity) {
}
