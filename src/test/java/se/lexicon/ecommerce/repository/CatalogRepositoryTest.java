package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import se.lexicon.ecommerce.entity.Category;
import se.lexicon.ecommerce.entity.Product;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class CatalogRepositoryTest {

    @Autowired
    private CategoryRepository categories;

    @Autowired
    private ProductRepository products;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesProductWithCategoryAndImageUrls() {
        Category category = categories.save(new Category("Electronics"));
        Product product = new Product("Keyboard", new BigDecimal("199.99"), category);
        product.getImageUrls().add("https://example.com/keyboard-front.jpg");
        product.getImageUrls().add("https://example.com/keyboard-back.jpg");

        products.saveAndFlush(product);
        Long productId = product.getId();
        Long categoryId = category.getId();
        assertThat(productId).isNotNull();
        assertThat(categoryId).isNotNull();
        entityManager.clear();

        Product reloaded = products.findById(productId).orElseThrow();
        assertThat(reloaded.getName()).isEqualTo("Keyboard");
        assertThat(reloaded.getPrice()).isEqualByComparingTo("199.99");
        assertThat(reloaded.getCategory().getId()).isEqualTo(categoryId);
        assertThat(reloaded.getImageUrls()).containsExactlyInAnyOrder(
                "https://example.com/keyboard-front.jpg",
                "https://example.com/keyboard-back.jpg");
    }

    @Test
    void multipleProductsCanShareOneCategory() {
        Category category = categories.save(new Category("Electronics"));
        Product keyboard = products.save(new Product("Keyboard", new BigDecimal("199.00"), category));
        Product mouse = products.saveAndFlush(new Product("Mouse", new BigDecimal("99.00"), category));
        Long categoryId = category.getId();
        entityManager.clear();

        Category reloaded = categories.findById(categoryId).orElseThrow();
        assertThat(reloaded.getProducts()).extracting(Product::getId)
                .containsExactlyInAnyOrder(keyboard.getId(), mouse.getId());
    }

    @Test
    void deletingProductKeepsSharedCategory() {
        Category category = categories.save(new Category("Electronics"));
        Product keyboard = products.saveAndFlush(new Product("Keyboard", new BigDecimal("199.00"), category));

        products.delete(keyboard);
        products.flush();
        entityManager.clear();

        assertThat(categories.findById(category.getId())).isPresent();
        assertThat(products.findById(keyboard.getId())).isEmpty();
    }

    @Test
    void findsCategoriesByNameAndKeywordIgnoringCase() {
        Category electronics = categories.save(new Category("Electronics"));
        categories.save(new Category("Books"));

        assertThat(categories.findByNameIgnoreCase("ELECTRONICS")).containsExactly(electronics);
        assertThat(categories.existsByNameIgnoreCase("electronics")).isTrue();
        assertThat(categories.existsByNameIgnoreCase("Clothing")).isFalse();
        assertThat(categories.findByNameContainingIgnoreCase("LECTR")).containsExactly(electronics);
        assertThat(categories.count()).isEqualTo(2);
    }

    @Test
    void findsProductsByCategoryAndPriceRange() {
        Category electronics = categories.save(new Category("Electronics"));
        Category books = categories.save(new Category("Books"));
        Product keyboard = products.save(new Product("Keyboard", new BigDecimal("199.00"), electronics));
        Product mouse = products.save(new Product("Mouse", new BigDecimal("99.00"), electronics));
        Product book = products.save(new Product("Java Basics", new BigDecimal("49.00"), books));

        assertThat(products.findByCategory_NameIgnoreCase("ELECTRONICS"))
                .containsExactlyInAnyOrder(keyboard, mouse);
        assertThat(products.findByPriceBetween(new BigDecimal("49.00"), new BigDecimal("99.00")))
                .containsExactlyInAnyOrder(book, mouse);
        assertThat(products.findByCategory_Id(electronics.getId()))
                .containsExactlyInAnyOrder(keyboard, mouse);
        assertThat(products.countByCategory_Id(electronics.getId())).isEqualTo(2);
    }

    @Test
    void findsProductsByKeywordAndSortsByPrice() {
        Category electronics = categories.save(new Category("Electronics"));
        Product keyboard = products.save(new Product("Keyboard", new BigDecimal("199.00"), electronics));
        Product mouse = products.save(new Product("Mouse", new BigDecimal("99.00"), electronics));

        assertThat(products.findByNameContainingIgnoreCase("KEY")).containsExactly(keyboard);
        assertThat(products.findByPriceLessThan(new BigDecimal("199.00"))).containsExactly(mouse);
        assertThat(products.findAllByOrderByPriceAsc()).containsExactly(mouse, keyboard);
        assertThat(products.findAllByOrderByPriceDesc()).containsExactly(keyboard, mouse);
    }

    @Test
    void rejectsNegativeProductPrice() {
        Category category = categories.save(new Category("Electronics"));

        assertThatThrownBy(() -> products.saveAndFlush(
                new Product("Keyboard", new BigDecimal("-1.00"), category)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void rejectsProductWithoutCategory() {
        assertThatThrownBy(() -> products.saveAndFlush(
                new Product("Keyboard", new BigDecimal("199.00"), null)))
                .isInstanceOfAny(ConstraintViolationException.class, DataIntegrityViolationException.class);
    }

    @Test
    void rejectsBlankCategoryName() {
        assertThatThrownBy(() -> categories.saveAndFlush(new Category("  ")))
                .isInstanceOf(ConstraintViolationException.class);
    }
}
