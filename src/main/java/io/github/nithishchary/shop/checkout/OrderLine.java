package io.github.nithishchary.shop.checkout;

import java.math.BigDecimal;
import io.github.nithishchary.shop.catalog.Product;
import jakarta.persistence.*;

@Embeddable
public class OrderLine {
    private Long productId;
    private String productName;
    private int photo;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal unitPrice;
    private int quantity;

    protected OrderLine() {}

    // Copy the sale facts. Later edits to the listing must leave the receipt intact.
    OrderLine(Product product, int quantity) {
        productId = product.getId();
        productName = product.getProductName();
        photo = product.getPhoto();
        unitPrice = product.getPrice();
        this.quantity = quantity;
    }

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getPhoto() { return photo; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getAmount() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
