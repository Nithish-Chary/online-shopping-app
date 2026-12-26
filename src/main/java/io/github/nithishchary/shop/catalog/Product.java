package io.github.nithishchary.shop.catalog;

import java.math.BigDecimal;
import java.util.List;

import io.github.nithishchary.shop.ShopException;
import jakarta.persistence.*;

@Entity
@Table(name = "shop_products")
public class Product {
    public static final List<String> CATEGORIES = List.of("Audio", "Travel", "Home", "Accessories");

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long revision;
    @Column(nullable = false)
    private Long vendorId;
    @Column(nullable = false, length = 80)
    private String productName;
    @Column(nullable = false, length = 240)
    private String productDescription;
    @Column(nullable = false)
    private String category;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    private int stockQuantity;
    // 1–8 select the sample photos. New products use the neutral shopping bag icon.
    private int photo;
    private boolean active = true;

    protected Product() {}

    public Product(Long vendorId, String category, String name, String description,
                   BigDecimal price, int stock, int photo) {
        this.vendorId = vendorId;
        this.photo = photo;
        revise(category, name, description, price, stock);
    }

    public void revise(String category, String name, String description, BigDecimal price, int stock) {
        if (!CATEGORIES.contains(category)) throw new ShopException("Choose a category from the list.");
        if (name.isBlank() || name.strip().length() > 80 || description.isBlank()
                || description.strip().length() > 240) {
            throw new ShopException("Enter a product name and description within the character limits.");
        }
        if (price == null || price.signum() <= 0 || price.scale() > 2 ||
                price.compareTo(new BigDecimal("999999.99")) > 0) {
            throw new ShopException("Enter a price from $0.01 to $999,999.99 with up to two decimals.");
        }
        if (stock < 0 || stock > 99999) throw new ShopException("Stock must be between 0 and 99,999.");
        this.category = category;
        this.productName = name.strip();
        this.productDescription = description.strip();
        this.price = price.setScale(2);
        this.stockQuantity = stock;
    }

    public void ensureAvailable(int quantity) {
        if (!active) throw new ShopException("An item is no longer listed. Remove it from your cart.");
        if (quantity < 1 || quantity > 99) throw new ShopException("Choose between 1 and 99 units.");
        if (quantity > stockQuantity) {
            throw new ShopException("There is not enough stock for " + productName + ". Check your quantity.");
        }
    }

    public void sell(int quantity) {
        ensureAvailable(quantity);
        stockQuantity -= quantity;
    }

    public void setActive(boolean active) { this.active = active; }
    public boolean isActive() { return active; }
    public Long getId() { return id; }
    public Long getRevision() { return revision; }
    public Long getVendorId() { return vendorId; }
    public String getProductName() { return productName; }
    public String getProductDescription() { return productDescription; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public int getPhoto() { return photo; }
}
