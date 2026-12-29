package se.lexicon.ecommerce.repository;

import org.springframework.data.repository.Repository;
import se.lexicon.ecommerce.entity.OrderItem;

import java.util.List;
import java.util.Optional;

// Order items are created and removed through Order; this repository only reads.
public interface OrderItemRepository extends Repository<OrderItem, Long> {

    Optional<OrderItem> findById(Long id);

    List<OrderItem> findByOrder_Id(Long orderId);

    List<OrderItem> findByProduct_Id(Long productId);

    List<OrderItem> findByQuantityGreaterThan(Integer quantity);
}
