package es.ugr.tienda.repository;

import es.ugr.tienda.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Pedidos de un usuario, del más reciente al más antiguo. */
    List<Order> findByUsernameOrderByCreatedAtDesc(String username);
}
