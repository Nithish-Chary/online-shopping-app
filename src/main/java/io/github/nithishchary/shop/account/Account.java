package io.github.nithishchary.shop.account;

import jakarta.persistence.*;

@Entity
@Table(name = "shop_accounts")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;
    @Column(nullable = false, unique = true, length = 180)
    private String email;
    @Column(nullable = false, length = 100)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Role role;
    private boolean enabled = true;
    private boolean sample;

    protected Account() {}

    Account(String name, String email, String passwordHash, Role role, boolean sample) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.sample = sample;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public boolean isSample() { return sample; }
    String passwordHash() { return passwordHash; }
    void setEnabled(boolean enabled) { this.enabled = enabled; }
}
