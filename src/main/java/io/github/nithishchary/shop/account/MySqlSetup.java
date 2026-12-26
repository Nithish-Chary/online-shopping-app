package io.github.nithishchary.shop.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

@Configuration
@Profile("mysql")
public class MySqlSetup {
    @Bean
    ApplicationRunner firstAdmin(AccountService service, AccountRepository accounts,
            @Value("${SHOP_ADMIN_EMAIL:}") String email, @Value("${SHOP_ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (email.isBlank() && password.isBlank()) return;
            if (email.isBlank() || password.isBlank()) {
                throw new IllegalStateException("Supply both admin settings or leave both unset.");
            }
            if (accounts.count() == 0) {
                service.create("Store admin", email, password, Role.ADMIN, false);
            }
        };
    }
}
