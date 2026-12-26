package io.github.nithishchary.shop.account;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(routes -> routes
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/assets/**", "/signin", "/signup", "/try/**", "/error").permitAll()
                .requestMatchers("/cart", "/cart/**", "/checkout", "/orders").hasRole("CUSTOMER")
                .requestMatchers("/vendor", "/vendor/**").hasRole("VENDOR")
                .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/signin").loginProcessingUrl("/login")
                .defaultSuccessUrl("/home", true).failureUrl("/signin?error").permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/"))
            .build();
    }
}
