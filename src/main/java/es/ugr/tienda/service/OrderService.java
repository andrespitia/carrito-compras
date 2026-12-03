package es.ugr.tienda.service;

import es.ugr.tienda.api.OrderRequest;
import es.ugr.tienda.model.Order;
import es.ugr.tienda.model.OrderLine;
import es.ugr.tienda.model.Product;
import es.ugr.tienda.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

   
    @Transactional
    public Order placeOrder(String username, OrderRequest request) {
        Order order = new Order(username);

        for (OrderRequest.Item item : request.items()) {
            Product product = productService.findById(item.productId());   

            if (product.getStock() < item.quantity()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock insuficiente de '" + product.getName() + "': quedan "
                        + product.getStock() + " unidades");
            }

            product.setStock(product.getStock() - item.quantity());
            order.addLine(new OrderLine(product, item.quantity()));
        }

        return orderRepository.save(order);
    }


    public List<Order> findByUser(String username) {
        return orderRepository.findByUsernameOrderByCreatedAtDesc(username);
    }
}
