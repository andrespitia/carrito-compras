package es.ugr.tienda.controller;

import es.ugr.tienda.cart.Cart;
import es.ugr.tienda.model.Product;
import es.ugr.tienda.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/cart")
public class CartController {

    private final Cart cart;
    private final ProductService productService;

    public CartController(Cart cart, ProductService productService) {
        this.cart = cart;
        this.productService = productService;
    }

    @GetMapping
    public String view(Model model) {
        model.addAttribute("cartItems", cart.getItems());
        model.addAttribute("total", cart.getTotal());
        return "cart";
    }

    
    @PostMapping("/add/{id}")
    public String add(@PathVariable Long id, RedirectAttributes redirect) {
        Product product = productService.findById(id);
        cart.add(product, 1);
        redirect.addFlashAttribute("message", "«" + product.getName() + "» añadido al carrito.");
        return "redirect:/products";
    }

    
    @PostMapping("/remove/{id}")
    public String remove(@PathVariable Long id) {
        cart.remove(id);
        return "redirect:/cart";
    }
}
