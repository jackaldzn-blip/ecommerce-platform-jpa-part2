package se.lexicon.ecommerce.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.ecommerce.entity.Category;
import se.lexicon.ecommerce.entity.Product;
import se.lexicon.ecommerce.repository.CategoryRepository;
import se.lexicon.ecommerce.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Comparator;

@Component
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CatalogDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogDataSeeder.class);

    private final CategoryRepository categories;
    private final ProductRepository products;

    public CatalogDataSeeder(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Category electronics = ensureCategory("Electronics");
        Category books = ensureCategory("Books");
        Category home = ensureCategory("Home & Office");

        ensureProduct("Wireless Mouse", "249.00", electronics);
        ensureProduct("Mechanical Keyboard", "699.00", electronics);
        ensureProduct("Java Fundamentals", "299.00", books);
        ensureProduct("Database Design", "349.00", books);
        ensureProduct("Coffee Mug", "79.00", home);
        ensureProduct("Desk Lamp", "199.00", home);

        log.info("Demo catalog seed completed.");
    }

    private Category ensureCategory(String name) {
        return categories.findByNameIgnoreCase(name).stream()
                .min(Comparator.comparing(Category::getId))
                .orElseGet(() -> categories.save(new Category(name)));
    }

    private void ensureProduct(String name, String price, Category category) {
        if (!products.existsByNameIgnoreCaseAndCategory_Id(name, category.getId())) {
            products.save(new Product(name, new BigDecimal(price), category));
        }
    }
}
