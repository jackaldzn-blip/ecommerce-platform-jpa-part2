package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import se.lexicon.ecommerce.entity.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired private OrderRepository orders;
    @Autowired private OrderItemRepository items;
    @Autowired private ProductRepository products;
    @Autowired private CategoryRepository categories;
    @Autowired private CustomerRepository customers;
    @Autowired private EntityManager entityManager;

    @Test
    void persistsOrderAndItemsWithStringStatusAndGeneratedDate() {
        Customer customer = customer("purchase@example.com");
        Product product = product("Keyboard");
        Order order = new Order(customer);
        OrderItem item = order.addItem(product, 2);
        order.setStatus(OrderStatus.PAID);

        orders.saveAndFlush(order);
        Long orderId = order.getId();
        Long itemId = item.getId();
        assertThat(order.getOrderDate()).isNotNull();
        assertThat(itemId).isNotNull();
        entityManager.clear();

        Order stored = orders.findById(orderId).orElseThrow();
        assertThat(stored.getCustomer().getId()).isEqualTo(customer.getId());
        assertThat(stored.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(stored.getItems()).hasSize(1);
        OrderItem storedItem = stored.getItems().getFirst();
        assertThat(storedItem.getId()).isEqualTo(itemId);
        assertThat(storedItem.getOrder().getId()).isEqualTo(orderId);
        assertThat(storedItem.getProduct().getId()).isEqualTo(product.getId());
        assertThat(storedItem.getQuantity()).isEqualTo(2);
        assertThat(storedItem.getPriceAtPurchase()).isEqualByComparingTo("199.00");

        Object status = entityManager.createNativeQuery("select status from orders where id = :id")
                .setParameter("id", orderId).getSingleResult();
        assertThat(String.valueOf(status)).isEqualTo("PAID");
    }

    @Test
    void rejectsOrderWithNoItems() {
        Order order = new Order(customer("empty@example.com"));

        assertThatThrownBy(() -> orders.saveAndFlush(order))
                .hasMessageContaining("Order must contain at least one item");
    }

    @Test
    void rejectsInvalidOrderItemQuantity() {
        Order order = new Order(customer("quantity@example.com"));
        order.addItem(product("Keyboard"), 0);

        assertThatThrownBy(() -> orders.saveAndFlush(order))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void rejectsOrderWithoutCustomer() {
        Order order = new Order(null);
        order.addItem(product("Keyboard"), 1);

        assertThatThrownBy(() -> orders.saveAndFlush(order))
                .isInstanceOfAny(ConstraintViolationException.class, DataIntegrityViolationException.class);
    }

    @Test
    void removesOrphanItemAndPreventsRemovingTheLastItem() {
        Order order = new Order(customer("orphan@example.com"));
        OrderItem first = order.addItem(product("Keyboard"), 1);
        OrderItem second = order.addItem(product("Mouse"), 1);
        orders.saveAndFlush(order);
        Long orderId = order.getId();
        Long firstId = first.getId();
        Long secondId = second.getId();

        order.removeItem(first);
        orders.flush();
        assertThatThrownBy(() -> order.removeItem(second))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least one item");
        entityManager.clear();

        assertThat(items.findById(firstId)).isEmpty();
        assertThat(orders.findById(orderId).orElseThrow().getItems())
                .extracting(OrderItem::getId).containsExactly(secondId);
    }

    @Test
    void deletingOrderRemovesItemsButKeepsCustomerAndProduct() {
        Customer customer = customer("delete@example.com");
        Product product = product("Keyboard");
        Order order = new Order(customer);
        OrderItem item = order.addItem(product, 1);
        orders.saveAndFlush(order);
        Long orderId = order.getId();
        Long itemId = item.getId();
        entityManager.clear();

        orders.deleteById(orderId);
        orders.flush();
        entityManager.clear();

        assertThat(orders.findById(orderId)).isEmpty();
        assertThat(items.findById(itemId)).isEmpty();
        assertThat(customers.findById(customer.getId())).isPresent();
        assertThat(products.findById(product.getId())).isPresent();
    }

    @Test
    void preservesPurchasePriceAfterProductPriceChanges() {
        Product product = product("Keyboard");
        Order order = new Order(customer("history@example.com"));
        OrderItem item = order.addItem(product, 1);
        orders.saveAndFlush(order);
        Long itemId = item.getId();

        product.setPrice(new BigDecimal("249.00"));
        products.saveAndFlush(product);
        entityManager.clear();

        OrderItem stored = items.findById(itemId).orElseThrow();
        assertThat(stored.getPriceAtPurchase()).isEqualByComparingTo("199.00");
        assertThat(stored.getProduct().getPrice()).isEqualByComparingTo("249.00");
    }

    @Test
    void findsOrdersByStatusWithItemsLoadedBeforeDetaching() {
        Customer customer = customer("status@example.com");
        Product product = product("Keyboard");
        Order paid = createOrder(customer, product, OrderStatus.PAID,
                Instant.parse("2026-12-01T10:00:00Z"));
        paid.addItem(product, 2);
        orders.flush();
        Order secondPaid = createOrder(customer, product, OrderStatus.PAID,
                Instant.parse("2026-12-02T10:00:00Z"));
        createOrder(customer, product, OrderStatus.CANCELLED,
                Instant.parse("2026-12-03T10:00:00Z"));
        entityManager.clear();

        List<Order> result = orders.findByStatus(OrderStatus.PAID);
        assertThat(result).extracting(Order::getId)
                .containsExactlyInAnyOrder(paid.getId(), secondPaid.getId());
        assertThat(result).allSatisfy(found ->
                assertThat(entityManager.getEntityManagerFactory().getPersistenceUnitUtil()
                        .isLoaded(found, "items")).isTrue());
        entityManager.clear();
        assertThat(result.stream().mapToInt(found -> found.getItems().size()).sum()).isEqualTo(3);
    }

    @Test
    void findsOrdersByCustomerDatesProductAndStatus() {
        Customer first = customer("first@example.com");
        Customer second = customer("second@example.com");
        Product keyboard = product("Keyboard");
        Product mouse = product("Mouse");
        Instant firstDate = Instant.parse("2026-12-01T10:00:00Z");
        Instant secondDate = Instant.parse("2026-12-02T10:00:00Z");
        Instant thirdDate = Instant.parse("2026-12-03T10:00:00Z");

        Order one = createOrder(first, keyboard, OrderStatus.PAID, firstDate);
        Order two = createOrder(first, mouse, OrderStatus.CREATED, secondDate);
        Order three = createOrder(second, keyboard, OrderStatus.PAID, thirdDate);

        assertThat(orders.findByCustomer_Id(first.getId())).containsExactlyInAnyOrder(one, two);
        assertThat(orders.findByOrderDateAfter(secondDate)).containsExactly(three);
        assertThat(orders.findByOrderDateBetween(firstDate, secondDate)).containsExactlyInAnyOrder(one, two);
        assertThat(orders.findDistinctByItems_Product_Id(keyboard.getId())).containsExactlyInAnyOrder(one, three);
        assertThat(orders.countByStatus(OrderStatus.PAID)).isEqualTo(2);
        assertThat(orders.findByCustomer_IdAndStatus(first.getId(), OrderStatus.PAID)).containsExactly(one);
    }

    @Test
    void findsOrderItemsByOrderProductAndQuantity() {
        Customer customer = customer("item-query@example.com");
        Product keyboard = product("Keyboard");
        Product mouse = product("Mouse");
        Order order = new Order(customer);
        OrderItem first = order.addItem(keyboard, 3);
        OrderItem second = order.addItem(mouse, 1);
        orders.saveAndFlush(order);

        assertThat(items.findByOrder_Id(order.getId())).containsExactlyInAnyOrder(first, second);
        assertThat(items.findByProduct_Id(keyboard.getId())).containsExactly(first);
        assertThat(items.findByQuantityGreaterThan(1)).containsExactly(first);
    }

    private Customer customer(String email) {
        Customer customer = new Customer();
        customer.setFirstName("Test");
        customer.setLastName("Customer");
        customer.setEmail(email);
        customer.setAddress(new Address("Main Street 1", "Kalmar", "392 31"));
        return customers.save(customer);
    }

    private Product product(String name) {
        Category category = categories.save(new Category("Electronics"));
        return products.save(new Product(name, new BigDecimal("199.00"), category));
    }

    private Order createOrder(Customer customer, Product product, OrderStatus status, Instant date) {
        Order order = new Order(customer);
        order.addItem(product, 1);
        order.setStatus(status);
        order.setOrderDate(date);
        return orders.saveAndFlush(order);
    }
}
