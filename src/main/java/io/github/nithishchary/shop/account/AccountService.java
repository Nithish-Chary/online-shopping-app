package io.github.nithishchary.shop.account;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import io.github.nithishchary.shop.ShopException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService implements UserDetailsService {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    public AccountService(AccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Account account = accounts.findByEmail(normalize(email))
                .orElseThrow(() -> new UsernameNotFoundException("Account unavailable"));
        return User.withUsername(account.getEmail()).password(account.passwordHash())
                .roles(account.getRole().name()).disabled(!account.isEnabled()).build();
    }

    @Transactional
    public Account register(String name, String email, String password, Role role) {
        if (role != Role.CUSTOMER && role != Role.VENDOR) {
            throw new ShopException("Please select customer or vendor.");
        }
        return create(name, email, password, role, false);
    }

    // Package-private so only the startup code can create the initial administrator.
    Account create(String name, String email, String password, Role role, boolean sample) {
        String address = normalize(email);
        if (name.isBlank() || name.strip().length() > 60) {
            throw new ShopException("Enter a name between 1 and 60 characters.");
        }
        if (address.length() > 180 || !address.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ShopException("Enter a valid email address.");
        }
        if (password.isBlank() || password.length() < 10 ||
                password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ShopException("Use 10 or more characters, up to 72 bytes, for your password.");
        }
        if (accounts.findByEmail(address).isPresent()) {
            throw new ShopException("That email is already registered. Try signing in.");
        }
        try {
            return accounts.saveAndFlush(new Account(name.strip(), address, encoder.encode(password), role, sample));
        } catch (DataIntegrityViolationException duplicate) {
            throw new ShopException("Could not create this account. Try a different email.");
        }
    }

    @Transactional
    public void setAccess(Long id, boolean enabled) {
        Account user = accounts.findById(id).orElseThrow(() -> new ShopException("Account unavailable."));
        if (user.getRole() == Role.ADMIN || user.isSample()) {
            throw new ShopException("Administrator and sample accounts stay enabled.");
        }
        user.setEnabled(enabled);
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
