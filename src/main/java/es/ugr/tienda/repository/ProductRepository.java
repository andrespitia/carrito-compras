package es.ugr.tienda.repository;

import es.ugr.tienda.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByStockGreaterThanOrderByNameAsc(Integer stock);
}
