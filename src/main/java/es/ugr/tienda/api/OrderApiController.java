package es.ugr.tienda.api;

import es.ugr.tienda.model.Order;
import es.ugr.tienda.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** API de pedidos. Requiere usuario autenticado (Basic Auth). */
@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Comprar: 201 con el pedido, 409 sin stock, 404 producto inexistente, 400 datos no válidos. */
    @PostMapping
    public ResponseEntity<Order> create(@Valid @RequestBody OrderRequest request, Authentication auth) {
        Order order = orderService.placeOrder(auth.getName(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(order.getId()).toUri();
        return ResponseEntity.created(location).body(order);
    }

    /** Mis pedidos. */
    @GetMapping
    public List<Order> mine(Authentication auth) {
        return orderService.findByUser(auth.getName());
    }
}
