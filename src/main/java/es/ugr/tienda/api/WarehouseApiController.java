
package es.ugr.tienda.api;

import es.ugr.tienda.model.Warehouse;
import es.ugr.tienda.repository.WarehouseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

//almacenes para el mapa 
@RestController
@RequestMapping("/api/warehouses")
public class WarehouseApiController {

    private final WarehouseRepository repository;

    public WarehouseApiController(WarehouseRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Warehouse> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Warehouse get(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Almacén no encontrado"));
    }
}