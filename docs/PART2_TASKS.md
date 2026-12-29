# Workshop tasks — E-commerce Platform JPA (Part 2)

**Student:** Anas Mokayad  
**Branch:** `feature/jpa-part2`

## 1. Preparation

- [x] Preserve the completed Part 1 baseline and original Git history in the individual repository.
- [x] Create and push the Part 2 feature branch.
- [x] Start the application and verify the database connection before implementing new entities.
- [x] Run the inherited Part 1 Maven verification build (BUILD SUCCESS).

## 2. Entities and ORM mapping

Catalog and promotion development passed local Maven verification. Orders and order items have been implemented; local verification is pending.

- [x] Category: identifier and name.
- [x] Product: identifier, name, image URL collection, price and mandatory category.
- [x] Product → Category: explicit fetch strategy and `category_id`; optional inverse products collection.
- [x] Promotion: identifier, unique code, start and end dates.
- [x] Product ↔ Promotion: Product owns the join table `products_promotions` (product_id, promotion_id), explicit fetch and no CascadeType.ALL.
- [ ] Order: identifier, order date, customer, items and status; map to the `orders` table.
- [ ] Order → Customer: mandatory many-to-one with `customer_id` and explicit fetch.
- [ ] Order ↔ OrderItem: bidirectional mapping with OrderItem owning `order_id`, correct mappedBy, cascading, orphan removal and explicit collection fetch.
- [ ] Enforce at least one OrderItem per saved order.
- [ ] OrderItem: identifier, quantity, price at purchase and mandatory order/product references; explicit product fetch.
- [ ] OrderStatus: CREATED, PAID, SHIPPED, CANCELLED; store as a string.
- [x] Verify product images are persisted in the `product_images` collection table.

## 3. Repository queries

| Repository | Required | Optional / advanced |
| --- | --- | --- |
| CategoryRepository | Case-insensitive name lookup; name existence | Keyword search; count |
| ProductRepository | Category name; price range | Name keyword; below price; price sorting; category count; category ID |
| OrderRepository | Customer ID; status with items fetched without N+1 | After date; between dates; contains product; status count; customer ID and status |
| PromotionRepository | Active on a given date | Code; starts after; ends before; no end date; active today |
| OrderItemRepository (optional) | — | Order ID; product ID; minimum quantity |

- [x] Verify required and optional CategoryRepository and ProductRepository queries.
- [x] Verify required and optional PromotionRepository queries.
- [ ] Implement all required repository queries.
- [ ] Implement applicable optional queries.
- [ ] Demonstrate the N+1 solution with `@EntityGraph` or JPQL `JOIN FETCH` in the order-status query.

## 4. Data seeding

- [ ] Insert initial categories before products.
- [ ] Link each product to an existing category.
- [ ] Ensure repeated startup does not create duplicates.

## 5. Verification and submission

- [ ] Verify entity constraints, mapping ownership, cascading, orphan removal, required repository methods and the order business rule.
- [ ] Verify recorded purchase prices are independent of later product price changes.
- [ ] Verify the N+1 loading strategy and idempotent data seeding.
- [ ] Run Maven verification and record actual results.
- [ ] Run the application with the MySQL profile and inspect the generated schema and seeded data.
- [ ] Complete descriptive commits and final documentation.
- [ ] Push the completed feature branch and submit its link.

Verification results will be recorded after execution; unchecked tasks are not yet claimed as complete.
