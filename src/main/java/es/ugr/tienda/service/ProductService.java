package es.ugr.tienda.service;

import es.ugr.tienda.model.Product;
import es.ugr.tienda.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return repository.findAll(Sort.by("name"));
    }
    
    public List<Product> findInStock() {
        return repository.findByStockGreaterThanOrderByNameAsc(0);
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe el producto con id " + id));
    }

    
    public Product create(Product product) {
        product.setId(null);
        return repository.save(product);
    }

   
    public Product update(Long id, Product data) {
        Product product = findById(id);
        product.setName(data.getName());
        product.setPrice(data.getPrice());
        product.setDescription(data.getDescription());
        product.setStock(data.getStock());        
        return repository.save(product);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
    
}
