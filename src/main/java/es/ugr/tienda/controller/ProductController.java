package es.ugr.tienda.controller;

import es.ugr.tienda.cart.Cart;
import es.ugr.tienda.model.Product;
import es.ugr.tienda.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final Cart cart;

    public ProductController(ProductService productService, Cart cart) {
        this.productService = productService;
        this.cart = cart;
    }

    /** READ: catálogo público. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        return "products";
    }

    /** El formulario de alta está en la página de administración. */
    @GetMapping("/add")
    public String addForm() {
        return "redirect:/admin";
    }

    /** CREATE: recibe el formulario de admin.html (campos name y price). */
    @PostMapping("/add")
    public String add(@Valid @ModelAttribute Product product, BindingResult result,
                      RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", firstError(result));
            return "redirect:/admin";
        }
        productService.create(product);
        redirect.addFlashAttribute("message", "Producto «" + product.getName() + "» añadido.");
        return "redirect:/admin";
    }

    /** Muestra product_form.html con los datos actuales del producto. */
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "product_form";
    }

    /** UPDATE: recibe el formulario de product_form.html. */
    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute Product product,
                       BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", firstError(result));
            return "redirect:/products/edit/" + id;
        }
        productService.update(id, product);
        redirect.addFlashAttribute("message", "Producto actualizado.");
        return "redirect:/admin";
    }

    /** DELETE: se puede lanzar desde el catálogo o desde administración; vuelve a la página de origen. */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @RequestHeader(value = "Referer", required = false) String referer,
                         RedirectAttributes redirect) {
        productService.delete(id);
        cart.remove(id); // por si estaba en el carrito de quien lo borra
        redirect.addFlashAttribute("message", "Producto eliminado.");
        boolean fromCatalog = referer != null && referer.matches(".*/products/?(\\?.*)?$");
        return fromCatalog ? "redirect:/products" : "redirect:/admin";
    }

    private String firstError(BindingResult result) {
        return result.getFieldErrors().isEmpty()
                ? "Datos no válidos"
                : result.getFieldErrors().get(0).getDefaultMessage();
    }
}
