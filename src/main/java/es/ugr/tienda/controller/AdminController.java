package es.ugr.tienda.controller;

import es.ugr.tienda.service.ExportService;
import es.ugr.tienda.service.ProductService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final ExportService exportService;

    public AdminController(ProductService productService, ExportService exportService) {
        this.productService = productService;
        this.exportService = exportService;
    }

    @GetMapping
    public String admin(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin";
    }

    
    @GetMapping("/export")
    public ResponseEntity<byte[]> export() {
        String script = exportService.exportProducts();
        //aqui es donde hace la exportacion del sql con el nombre 
        String fileName = "productos_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType("application/sql; charset=UTF-8"))
                .body(script.getBytes(StandardCharsets.UTF_8));
    }
}
