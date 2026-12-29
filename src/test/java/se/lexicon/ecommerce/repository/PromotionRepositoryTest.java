package se.lexicon.ecommerce.repository;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import se.lexicon.ecommerce.entity.Category;
import se.lexicon.ecommerce.entity.Product;
import se.lexicon.ecommerce.entity.Promotion;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class PromotionRepositoryTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 15);

    @Autowired
    private PromotionRepository promotions;

    @Autowired
    private ProductRepository products;

    @Autowired
    private CategoryRepository categories;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsManyToManyRelationshipsAndNavigatesBothSides() {
        Category category = categories.save(new Category("Electronics"));
        Product keyboard = new Product("Keyboard", new BigDecimal("199.00"), category);
        Product mouse = new Product("Mouse", new BigDecimal("99.00"), category);
        Promotion winter = promotions.save(new Promotion("WINTER", DATE, DATE.plusDays(10)));
        Promotion loyalty = promotions.save(new Promotion("LOYALTY", DATE, null));

        keyboard.addPromotion(winter);
        keyboard.addPromotion(loyalty);
        mouse.addPromotion(winter);

        products.save(keyboard);
        products.saveAndFlush(mouse);
        Long winterId = winter.getId();
        Long keyboardId = keyboard.getId();
        Long mouseId = mouse.getId();
        entityManager.clear();

        Product reloaded = products.findById(keyboardId).orElseThrow();
        assertThat(reloaded.getPromotions()).extracting(Promotion::getCode)
                .containsExactlyInAnyOrder("WINTER", "LOYALTY");
        assertThat(promotions.findById(winterId).orElseThrow().getProducts())
                .extracting(Product::getId).containsExactlyInAnyOrder(keyboardId, mouseId);
    }

    @Test
    void removingAssociationKeepsPromotionAndOtherProductLinks() {
        Category category = categories.save(new Category("Electronics"));
        Promotion promotion = promotions.save(new Promotion("WINTER", DATE, null));
        Product first = new Product("Keyboard", new BigDecimal("199.00"), category);
        Product second = new Product("Mouse", new BigDecimal("99.00"), category);
        first.addPromotion(promotion);
        second.addPromotion(promotion);
        products.save(first);
        products.saveAndFlush(second);

        first.removePromotion(promotion);
        products.flush();
        entityManager.clear();

        assertThat(products.findById(first.getId()).orElseThrow().getPromotions()).isEmpty();
        assertThat(promotions.findById(promotion.getId()).orElseThrow().getProducts())
                .extracting(Product::getId).containsExactly(second.getId());
    }

    @Test
    void deletingOneProductDoesNotDeleteSharedPromotion() {
        Category category = categories.save(new Category("Electronics"));
        Promotion promotion = promotions.save(new Promotion("WINTER", DATE, null));
        Product first = new Product("Keyboard", new BigDecimal("199.00"), category);
        Product second = new Product("Mouse", new BigDecimal("99.00"), category);
        first.addPromotion(promotion);
        second.addPromotion(promotion);
        products.save(first);
        products.saveAndFlush(second);

        Long firstId = first.getId();
        Long secondId = second.getId();
        Long promotionId = promotion.getId();
        entityManager.clear();
        products.deleteById(firstId);
        products.flush();
        entityManager.clear();

        assertThat(products.findById(firstId)).isEmpty();
        assertThat(promotions.findById(promotionId).orElseThrow().getProducts())
                .extracting(Product::getId).containsExactly(secondId);
    }

    @Test
    void findsActivePromotionsIncludingBothDateBoundariesAndOpenEndedPromotions() {
        Promotion starting = promotions.save(new Promotion("START", DATE, DATE.plusDays(7)));
        Promotion ending = promotions.save(new Promotion("END", DATE.minusDays(7), DATE));
        Promotion open = promotions.save(new Promotion("OPEN", DATE.minusDays(3), null));
        promotions.save(new Promotion("FUTURE", DATE.plusDays(1), DATE.plusDays(10)));
        promotions.save(new Promotion("EXPIRED", DATE.minusDays(10), DATE.minusDays(1)));

        assertThat(promotions.findActiveOn(DATE)).containsExactlyInAnyOrder(starting, ending, open);
    }

    @Test
    void findsPromotionsByCodeAndDates() {
        Promotion past = promotions.save(new Promotion("PAST", DATE.minusDays(10), DATE.minusDays(1)));
        Promotion future = promotions.save(new Promotion("FUTURE", DATE.plusDays(1), DATE.plusDays(10)));
        Promotion open = promotions.save(new Promotion("OPEN", DATE, null));

        assertThat(promotions.findByCode("OPEN")).contains(open);
        assertThat(promotions.findByStartDateAfter(DATE)).containsExactly(future);
        assertThat(promotions.findByEndDateBefore(DATE)).containsExactly(past);
        assertThat(promotions.findByEndDateIsNull()).containsExactly(open);
    }

    @Test
    void findsPromotionsActiveToday() {
        LocalDate today = LocalDate.now();
        Promotion active = promotions.save(new Promotion("TODAY", today.minusDays(1), today.plusDays(1)));
        promotions.save(new Promotion("TOMORROW", today.plusDays(1), null));

        assertThat(promotions.findActiveToday()).containsExactly(active);
    }

    @Test
    void rejectsEndDateBeforeStartDate() {
        assertThatThrownBy(() -> promotions.saveAndFlush(
                new Promotion("INVALID", DATE, DATE.minusDays(1))))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void rejectsDuplicatePromotionCode() {
        promotions.saveAndFlush(new Promotion("WINTER", DATE, null));

        assertThatThrownBy(() -> promotions.saveAndFlush(new Promotion("WINTER", DATE, null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
