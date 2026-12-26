package io.github.nithishchary.shop;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import io.github.nithishchary.shop.account.*;
import io.github.nithishchary.shop.catalog.*;
import io.github.nithishchary.shop.checkout.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ShoppingFlowTest {
    @Autowired MockMvc mvc;
    @Autowired AccountRepository accounts;
    @Autowired AccountService users;
    @Autowired PasswordEncoder encoder;
    @Autowired ProductRepository products;
    @Autowired CatalogService catalog;
    @Autowired OrderService shop;
    @Autowired OrderRepository orders;

    private Account buyer;
    private Long seller;
    private Product product;

    @BeforeEach
    void setUp() {
        seller = accounts.findByEmail(DemoData.email(Role.VENDOR)).orElseThrow().getId();
        buyer = customer();
        product = item(3);
    }

    Account customer() {
        return users.register("Sample", UUID.randomUUID() + "@example.test", UUID.randomUUID().toString(), Role.CUSTOMER);
    }

    Product item(int stock) {
        return products.save(new Product(seller, "Home", "Test bowl", "Ceramic", new BigDecimal("12.35"), stock, 0));
    }

    Product reload(Product original) {
        return products.findById(original.getId()).orElseThrow();
    }

    void add(int units) {
        shop.add(buyer.getEmail(), product.getId(), units);
    }

    @Test
    void checkoutCopiesPricesDeductsStockAndClearsOnlyThisCart() {
        add(1);
        add(1);
        Product second = item(4);
        shop.add(buyer.getEmail(), second.getId(), 1);
        OrderEntity saved = shop.checkout(buyer.getEmail(), new BigDecimal("37.05"));
        assertThat(saved.getLines()).hasSize(2);
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("37.05");
        assertThat(reload(product).getStockQuantity()).isEqualTo(1);
        assertThat(reload(second).getStockQuantity()).isEqualTo(3);
        assertThat(shop.cart(buyer.getId()).getRows()).isEmpty();

        catalog.save(seller, product.getId(), "Home", "New name", "Updated", new BigDecimal("30"), 7,
                reload(product).getRevision());
        OrderLine line = orders.findById(saved.getId()).orElseThrow().getLines().get(0);
        assertThat(line.getProductName()).isEqualTo("Test bowl");
        assertThat(line.getUnitPrice()).isEqualByComparingTo("12.35");
        assertThat(line.getQuantity()).isEqualTo(2);
    }

    @Test
    void repeatCheckoutCannotCreateASecondOrder() {
        add(1);
        shop.checkout(buyer.getEmail(), new BigDecimal("12.35"));
        assertThatThrownBy(() -> shop.checkout(buyer.getEmail(), new BigDecimal("12.35")))
                .isInstanceOf(ShopException.class).hasMessageContaining("empty");
        assertThat(orders.findByBuyerIdOrderByIdDesc(buyer.getId())).hasSize(1);
        assertThat(reload(product).getStockQuantity()).isEqualTo(2);
    }

    @Test
    void unavailableSecondItemRollsBackTheEntireOrder() {
        add(1);
        Product last = item(1);
        shop.add(buyer.getEmail(), last.getId(), 1);
        catalog.save(seller, last.getId(), "Home", "Sold out", "Sold", new BigDecimal("12.35"), 0, last.getRevision());
        assertThatThrownBy(() -> shop.checkout(buyer.getEmail(), new BigDecimal("24.70")))
                .isInstanceOf(ShopException.class).hasMessageContaining("stock");
        assertThat(reload(product).getStockQuantity()).isEqualTo(3);
        assertThat(shop.cart(buyer.getId()).getRows()).hasSize(2);
        assertThat(orders.findByBuyerIdOrderByIdDesc(buyer.getId())).isEmpty();
    }

    @Test
    void oldTotalRequiresReviewWhenVendorChangesPrice() {
        add(1);
        catalog.save(seller, product.getId(), "Home", "Bowl", "Pottery", new BigDecimal("18"), 3, product.getRevision());
        assertThatThrownBy(() -> shop.checkout(buyer.getEmail(), new BigDecimal("12.35")))
                .isInstanceOf(ShopException.class).hasMessageContaining("total changed");
        assertThat(reload(product).getStockQuantity()).isEqualTo(3);
        assertThat(shop.cart(buyer.getId()).getTotal()).isEqualByComparingTo("18.00");
    }

    @Test
    void twoCustomersCannotBothBuyTheLastUnit() throws Exception {
        Account other = customer();
        Product last = item(1);
        List<String> emails = List.of(buyer.getEmail(), other.getEmail());
        emails.forEach(email -> shop.add(email, last.getId(), 1));
        CyclicBarrier gate = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<String>> results = emails.stream().map(email -> pool.submit(() -> {
                gate.await(10, TimeUnit.SECONDS);
                try {
                    shop.checkout(email, new BigDecimal("12.35"));
                    return "placed";
                } catch (ShopException ex) {
                    if (!ex.getMessage().contains("stock")) throw ex;
                    return "sold out";
                }
            })).toList();
            assertThat(List.of(results.get(0).get(15, TimeUnit.SECONDS), results.get(1).get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder("placed", "sold out");
            assertThat(reload(last).getStockQuantity()).isZero();
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void quantityMustBePositiveAndWithinStockIncludingRepeatAdds() {
        assertThatThrownBy(() -> add(-1)).isInstanceOf(ShopException.class);
        add(3);
        assertThatThrownBy(() -> add(1)).isInstanceOf(ShopException.class);
        assertThatThrownBy(() -> shop.update(buyer.getEmail(), product.getId(), 0))
                .isInstanceOf(ShopException.class);
        assertThat(shop.cart(buyer.getId()).getTotal()).isEqualByComparingTo("37.05");
    }

    @Test
    void anotherCustomersCartCannotBeChanged() {
        add(1);
        Account other = customer();
        assertThatThrownBy(() -> shop.remove(other.getEmail(), product.getId())).isInstanceOf(ShopException.class);
        assertThatThrownBy(() -> shop.update(other.getEmail(), product.getId(), 2)).isInstanceOf(ShopException.class);
        assertThat(shop.cart(other.getId()).getRows()).isEmpty();
        assertThat(shop.cart(buyer.getId()).getRows()).hasSize(1);
    }

    @Test
    void aVendorCannotChangeAnotherSellersProduct() {
        assertThatThrownBy(() -> catalog.setListing(seller + 100, product.getId(), false, product.getRevision()))
                .isInstanceOf(ShopException.class);
        assertThat(reload(product).isActive()).isTrue();
    }

    @Test
    void staleInventoryFormCannotUndoASale() {
        add(1);
        shop.checkout(buyer.getEmail(), new BigDecimal("12.35"));
        assertThatThrownBy(() -> catalog.save(seller, product.getId(), "Home", "Bowl", "Clay",
                new BigDecimal("15"), 3, product.getRevision())).isInstanceOf(ShopException.class);
        assertThat(reload(product).getStockQuantity()).isEqualTo(2);
    }

    @Test
    void archivedProductsDisappearAndCanStillBeRemovedFromCarts() {
        add(1);
        catalog.setListing(seller, product.getId(), false, product.getRevision());
        assertThat(catalog.search("bowl", "Home", "low")).extracting(Product::getId).doesNotContain(product.getId());
        assertThat(shop.cart(buyer.getId()).isReady()).isFalse();
        shop.remove(buyer.getEmail(), product.getId());
        assertThat(shop.cart(buyer.getId()).getRows()).isEmpty();
    }

    @Test
    void categorySearchAndPriceSortWorkTogether() {
        assertThat(catalog.search("e", "Audio", "low")).extracting(Product::getProductName)
                .containsExactly("Pocket Speaker", "Arc Headphones");
        assertThat(catalog.search("HEAD", "Travel", "")).isEmpty();
    }

    @Test
    void accountsUseEncodedPasswordsAndRejectPublicAdminSignup() {
        String password = UUID.randomUUID().toString();
        Account person = users.register("Visitor", "Visitor@Example.test", password, Role.VENDOR);
        String hash = users.loadUserByUsername(person.getEmail()).getPassword();
        assertThat(hash).isNotEqualTo(password);
        assertThat(encoder.matches(password, hash)).isTrue();
        assertThatThrownBy(() -> users.register("Other", "visitor@example.test", password, Role.CUSTOMER))
                .isInstanceOf(ShopException.class);
        assertThatThrownBy(() -> users.register("Other", "new@example.test", password, Role.ADMIN))
                .isInstanceOf(ShopException.class);
    }

    @Test
    void customersCannotAccessStaffRoutesAndPostsRequireCsrf() throws Exception {
        var customer = user(buyer.getEmail()).roles("CUSTOMER");
        mvc.perform(get("/admin").with(customer)).andExpect(status().isForbidden());
        mvc.perform(get("/vendor").with(customer)).andExpect(status().isForbidden());
        mvc.perform(post("/checkout").with(customer)).andExpect(status().isForbidden());
        mvc.perform(get("/orders")).andExpect(status().is3xxRedirection());
    }

    @Test
    void disabledAccountCannotPlaceAnOrder() {
        add(1);
        users.setAccess(buyer.getId(), false);
        assertThat(users.loadUserByUsername(buyer.getEmail()).isEnabled()).isFalse();
        assertThatThrownBy(() -> shop.checkout(buyer.getEmail(), new BigDecimal("12.35")))
                .isInstanceOf(ShopException.class);
        assertThatThrownBy(() -> users.setAccess(seller, false)).isInstanceOf(ShopException.class);
    }

    @Test
    void orderFormUsesTheSignedInCustomerAndRedirectsToHistory() throws Exception {
        var customer = user(buyer.getEmail()).roles("CUSTOMER");
        mvc.perform(post("/cart/add").with(customer).with(csrf())
                .param("productId", product.getId().toString()).param("quantity", "2"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(post("/checkout").with(customer).with(csrf()).param("displayedTotal", "24.70"))
                .andExpect(redirectedUrl("/orders"));
        assertThat(orders.findByBuyerIdOrderByIdDesc(buyer.getId())).hasSize(1);
    }
}
