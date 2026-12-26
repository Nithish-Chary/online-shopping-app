package io.github.nithishchary.shop.account;

import java.math.BigDecimal;
import java.util.*;

import io.github.nithishchary.shop.catalog.*;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Created only for the temporary, loopback demo. No saved login secrets. */
@Component
@Profile("demo & !mysql")
public class DemoData implements ApplicationRunner {
    private final AccountService accounts;
    private final ProductRepository products;
    private final Map<Role, String> secrets = new EnumMap<>(Role.class);

    public DemoData(AccountService accounts, ProductRepository products) {
        this.accounts = accounts;
        this.products = products;
    }

    public static String email(Role role) {
        return role.name().toLowerCase(Locale.ROOT) + "@example.test";
    }

    @Override
    public void run(ApplicationArguments args) {
        sample("Maya", Role.CUSTOMER);
        Account vendor = sample("Studio North", Role.VENDOR);
        sample("Alex", Role.ADMIN);
        Long seller = vendor.getId();
        products.saveAll(List.of(
            item(seller, "Audio", "Arc Headphones", "Cushioned over-ear headphones in burnt orange.", "89.00", 12, 1),
            item(seller, "Travel", "Field Backpack", "An everyday canvas pack with a padded sleeve.", "64.00", 8, 2),
            item(seller, "Home", "Dome Table Lamp", "A warm pool of light for a desk or bedside.", "48.00", 6, 3),
            item(seller, "Travel", "Loop Bottle", "Insulated steel with a carry loop, 600 ml.", "24.50", 15, 4),
            item(seller, "Audio", "Pocket Speaker", "Portable wireless audio with a woven finish.", "42.00", 9, 5),
            item(seller, "Accessories", "Weekender Cap", "Washed cotton with an adjustable strap.", "22.00", 18, 6),
            item(seller, "Home", "Studio Notebook", "A5 clothbound journal with 160 lined pages.", "14.00", 20, 7),
            item(seller, "Accessories", "Vista Sunglasses", "Classic square frames in warm tortoiseshell.", "36.00", 7, 8)
        ));
    }

    private Account sample(String name, Role role) {
        String secret = UUID.randomUUID().toString();
        secrets.put(role, secret);
        return accounts.create(name, email(role), secret, role, true);
    }

    private Product item(Long vendor, String category, String name, String note, String price, int stock, int photo) {
        return new Product(vendor, category, name, note, new BigDecimal(price), stock, photo);
    }

    public void signIn(Role role, HttpServletRequest request) throws ServletException {
        request.changeSessionId();
        request.login(email(role), secrets.get(role));
    }
}
