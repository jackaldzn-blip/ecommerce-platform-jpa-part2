package se.lexicon.ecommerce.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity(name = "CustomerOrder")
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Instant orderDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.CREATED;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotEmpty(message = "Order must contain at least one item")
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> items = new ArrayList<>();

    public Order(Customer customer) {
        this.customer = customer;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderItem addItem(Product product, Integer quantity) {
        OrderItem item = new OrderItem(product, quantity);
        addItem(item);
        return item;
    }

    public void addItem(OrderItem item) {
        Objects.requireNonNull(item, "item");
        if (item.getOrder() != null && item.getOrder() != this) {
            throw new IllegalArgumentException("Order item already belongs to another order");
        }
        if (!items.contains(item)) {
            items.add(item);
            item.assignOrder(this);
        }
    }

    public void removeItem(OrderItem item) {
        if (!items.contains(item)) {
            return;
        }
        if (items.size() == 1) {
            throw new IllegalStateException("Order must contain at least one item");
        }
        items.remove(item);
        item.assignOrder(null);
    }

    @PrePersist
    void prePersist() {
        ensureItemsPresent();
        if (orderDate == null) {
            orderDate = Instant.now();
        }
    }

    @PreUpdate
    void ensureItemsPresent() {
        if (items.isEmpty()) {
            throw new IllegalStateException("Order must contain at least one item");
        }
    }
}
