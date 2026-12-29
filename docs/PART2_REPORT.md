# Workshop report — E-commerce Platform JPA (Part 2)

**Student:** Anas Mokayad  
**Submission branch:** [feature/jpa-part2](https://github.com/jackaldzn-blip/ecommerce-platform-jpa-part2/tree/feature/jpa-part2)

## Objective

Extend the Part 1 customer persistence model with product categories, promotions and orders. The existing Group 4 source code, history and report are preserved in the individual repository. Part 2 was developed on a separate branch.

## Implementation Summary

I continued from our Group 4 Part 1 project in a separate individual repository, preserving the existing entities and Git history. I extended the persistence layer to support categories, products, promotions, orders and order items.

With AI assistance, I implemented the JPA relationships, including ownership, cascading, orphan removal and lazy fetching, as well as the required and optional repository queries. I used JPQL JOIN FETCH to avoid the N+1 problem when loading order items and added automatic data seeding with duplicate prevention.

I performed local verification after each development phase and verified the MySQL schema, which contained ten tables, three categories and six products. The completed feature branch was then merged into `main` and retained for submission.

## Implementation

```mermaid
erDiagram
    ADDRESSES ||--o| CUSTOMERS : address_id
    USER_PROFILES o|--o| CUSTOMERS : profile_id
    CATEGORIES ||--o{ PRODUCTS : category_id
    PRODUCTS ||--o{ PRODUCT_IMAGES : product_id
    PRODUCTS ||--o{ PRODUCTS_PROMOTIONS : product_id
    PROMOTIONS ||--o{ PRODUCTS_PROMOTIONS : promotion_id
    CUSTOMERS ||--o{ ORDERS : customer_id
    ORDERS ||--|{ ORDER_ITEMS : order_id
    PRODUCTS ||--o{ ORDER_ITEMS : product_id
```

| Relationship | Mapping and ownership |
| --- | --- |
| Product–Category | Product owns the mandatory many-to-one relationship; Category has an inverse products collection. |
| Product–Promotion | Product owns the shared many-to-many join table. No cascading removal of shared promotions. |
| Order–Customer | Order owns the mandatory many-to-one relationship. |
| Order–OrderItem | OrderItem owns the foreign key. Order manages its items with cascading and orphan removal. |
| OrderItem–Product | OrderItem references a mandatory existing product without cascading its lifecycle. |
| Product–Images | Image URLs are stored using an element collection. |

The Part 2 associations explicitly use lazy fetching. Order status is mapped as a string, and the order date is set when first persisted if not already provided. The order aggregate prevents saving an empty order or removing its final item. Purchase prices are copied into OrderItem and retained even if the current product price changes.

Promotions use inclusive start and end dates; an absent end date means an open-ended promotion. An end date before the start is invalid.

## Repository layer

The required and applicable optional repository queries are implemented for Category, Product, Promotion and Order. The optional OrderItemRepository exposes read-only queries because items are managed by Order.

The status query avoids the N+1 problem for order items through JPQL:

```java
@Query("""
        select distinct o from CustomerOrder o
        left join fetch o.items
        where o.status = :status
        """)
List<Order> findByStatus(@Param("status") OrderStatus status);
```

The JPA entity name is CustomerOrder while the Java class is Order and the table is orders. The fetch join loads the associated items with the orders rather than fetching each order's items separately.

## Data seeding

CatalogDataSeeder automatically creates three categories and six products during startup, creating categories first. It checks existing categories and products before insertion and preserves existing values. Seeding is disabled for regular automated tests so that test fixtures remain independent.

## Verification

The local Maven verification build returned BUILD SUCCESS after each implementation phase, including the final data-seeding phase. Thirty new test methods cover catalog persistence and queries, promotions, order relationships and lifecycle, purchase price preservation, the fetch-join strategy, and idempotent seeding.

The MySQL profile was verified against MySQL 8.4.9 in the separate local database ecommerce_jpa_part2. The schema inspection and repeated count checks returned:

| Check | Result |
| --- | --- |
| Generated tables | 10 expected tables present |
| Seed categories | 3 |
| Seed products | 6 |
| Repeated category count | 3 — unchanged |
| Repeated product count | 6 — unchanged |

The expected tables are addresses, categories, customers, order_items, orders, product_images, products, products_promotions, promotions and user_profiles. The MySQL verification confirmed table presence and seeded row counts; relationship behavior and validation were tested through the automated H2 suite. Individual MySQL foreign-key definitions were not separately inspected.

An initial MySQL startup failed because the DB_USERNAME environment variable was missing from the PowerShell session. Supplying the database URL, username and password in the same session resolved the connection.

## Outcome

The scope is complete, including the extra data-seeding task. The [task checklist](PART2_TASKS.md) records development and verification progress. The completed feature branch is ready for submission; the original team repository and Part 1 baseline have not been changed.
