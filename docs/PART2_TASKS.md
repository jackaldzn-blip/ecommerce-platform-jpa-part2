# Workshop tasks — E-commerce Platform JPA (Part 2)

**Student:** Anas Mokayad  
**Branch:** `feature/jpa-part2`

## 1. Preparation

- [x] Preserve the completed Part 1 baseline and original Git history in the individual repository.
- [x] Create and push the Part 2 feature branch.
- [x] Start the application and verify the database connection before implementing new entities.
- [x] Run the inherited Part 1 Maven verification build (BUILD SUCCESS).

## 2. Entities and ORM mapping

All implementation phases passed local Maven verification.

- [x] Category: identifier and name.
- [x] Product: identifier, name, image URL collection, price and mandatory category.
- [x] Product → Category: explicit fetch strategy and `category_id`; optional inverse products collection.
- [x] Promotion: identifier, unique code, start and end dates.
- [x] Product ↔ Promotion: Product owns the join table `products_promotions` (product_id, promotion_id), explicit fetch and no CascadeType.ALL.
- [x] Order: identifier, order date, customer, items and status; map to the `orders` table.
- [x] Order → Customer: mandatory many-to-one with `customer_id` and explicit fetch.
- [x] Order ↔ OrderItem: bidirectional mapping with OrderItem owning `order_id`, correct mappedBy, cascading, orphan removal and explicit collection fetch.
- [x] Enforce at least one OrderItem per saved order.
- [x] OrderItem: identifier, quantity, price at purchase and mandatory order/product references; explicit product fetch.
- [x] OrderStatus: CREATED, PAID, SHIPPED, CANCELLED; store as a string.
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
- [x] Implement all required repository queries.
- [x] Implement applicable optional queries.
- [x] Demonstrate the N+1 solution with `@EntityGraph` or JPQL `JOIN FETCH` in the order-status query.

## 4. Data seeding

- [x] Insert initial categories before products.
- [x] Link each product to an existing category.
- [x] Ensure repeated startup does not create duplicates.

## 5. Verification and submission

- [x] Verify entity constraints, mapping ownership, cascading, orphan removal, required repository methods and the order business rule.
- [x] Verify recorded purchase prices are independent of later product price changes.
- [x] Verify the N+1 loading strategy and idempotent data seeding.
- [x] Run Maven verification and record actual results.
- [x] Run the application with the MySQL profile and inspect the generated schema and seeded data.
- [x] Complete descriptive commits and final documentation.
- [x] Push the completed feature branch.
- [ ] Submit the branch link to the instructor.

See the [Part 2 workshop report](PART2_REPORT.md) for implementation and verification results.
