package se.lexicon.ecommerce.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.ecommerce.entity.Category;
import se.lexicon.ecommerce.entity.Product;
import se.lexicon.ecommerce.repository.CategoryRepository;
import se.lexicon.ecommerce.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "app.seed.enabled=true",
        "spring.datasource.url=jdbc:h2:mem:ecommerce_jpa_seed_test"
})
@Transactional
class CatalogDataSeederTest {

    @Autowired private CatalogDataSeeder seeder;
    @Autowired private CategoryRepository categories;
    @Autowired private ProductRepository products;

    @Test
    void startupSeedsCategoriesBeforeTheirProducts() {
        assertThat(categories.count()).isEqualTo(3);
        assertThat(products.count()).isEqualTo(6);
        for (String name : List.of("Electronics", "Books", "Home & Office")) {
            Category category = categories.findByNameIgnoreCase(name).getFirst();
            assertThat(products.countByCategory_Id(category.getId())).isEqualTo(2);
        }
    }

    @Test
    void rerunningSeederDoesNotCreateDuplicateRecords() {
        List<Long> categoryIds = categories.findAll().stream().map(Category::getId).toList();
        List<Long> productIds = products.findAll().stream().map(Product::getId).toList();

        seeder.run(new DefaultApplicationArguments());
        seeder.run(new DefaultApplicationArguments());

        assertThat(categories.findAll()).extracting(Category::getId)
                .containsExactlyInAnyOrderElementsOf(categoryIds);
        assertThat(products.findAll()).extracting(Product::getId)
                .containsExactlyInAnyOrderElementsOf(productIds);
    }

    @Test
    void restoresMissingSeedEntriesWithoutOverwritingExistingData() {
        Product mouse = products.findByNameContainingIgnoreCase("Wireless Mouse").getFirst();
        mouse.setPrice(new BigDecimal("259.00"));
        products.saveAndFlush(mouse);

        Product mug = products.findByNameContainingIgnoreCase("Coffee Mug").getFirst();
        products.delete(mug);
        products.flush();

        Category custom = categories.save(new Category("Custom"));
        products.saveAndFlush(new Product("Custom Product", new BigDecimal("100.00"), custom));

        seeder.run(new DefaultApplicationArguments());

        assertThat(categories.count()).isEqualTo(4);
        assertThat(products.count()).isEqualTo(7);
        assertThat(products.findById(mouse.getId()).orElseThrow().getPrice())
                .isEqualByComparingTo("259.00");
        assertThat(products.findByNameContainingIgnoreCase("Coffee Mug")).hasSize(1);
        assertThat(products.findByNameContainingIgnoreCase("Custom Product")).hasSize(1);
    }
}
