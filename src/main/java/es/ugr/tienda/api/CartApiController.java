package es.ugr.tienda.api;

import es.ugr.tienda.cart.Cart;
import es.ugr.tienda.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/cart")
public class CartApiController {

    private final Cart cart;
    private final ProductService productService;

    public CartApiController(Cart cart, ProductService productService) {
        this.cart = cart;
        this.productService = productService;
    }

    @GetMapping
    public CartDto view() {
        return CartDto.of(cart);
    }

    @PostMapping("/items")
    public CartDto add(@Valid @RequestBody CartItemRequest request) {
        cart.add(productService.findById(request.productId()), request.quantity());
        return CartDto.of(cart);
    }

    @PutMapping("/items/{productId}")
    public CartDto updateQuantity(@PathVariable Long productId, @Valid @RequestBody QuantityRequest request) {
        cart.updateQuantity(productId, request.quantity());
        return CartDto.of(cart);
    }

    @DeleteMapping("/items/{productId}")
    public CartDto remove(@PathVariable Long productId) {
        cart.remove(productId);
        return CartDto.of(cart);
    }

    @DeleteMapping
    public CartDto clear() {
        cart.clear();
        return CartDto.of(cart);
    }
}
