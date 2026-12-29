package se.lexicon.ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.lexicon.ecommerce.entity.Order;
import se.lexicon.ecommerce.entity.OrderStatus;

import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomer_Id(Long customerId);

    // Fetch items in the same SQL query rather than one query per order.
    @Query("""
            select distinct o from CustomerOrder o
            left join fetch o.items
            where o.status = :status
            """)
    List<Order> findByStatus(@Param("status") OrderStatus status);

    List<Order> findByOrderDateAfter(Instant date);

    List<Order> findByOrderDateBetween(Instant start, Instant end);

    List<Order> findDistinctByItems_Product_Id(Long productId);

    long countByStatus(OrderStatus status);

    List<Order> findByCustomer_IdAndStatus(Long customerId, OrderStatus status);
}
