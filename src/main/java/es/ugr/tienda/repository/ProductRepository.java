package es.ugr.tienda.repository;

import es.ugr.tienda.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product, Long> {
}
