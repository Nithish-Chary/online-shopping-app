package io.github.nithishchary.shop.checkout;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(columnNames = {"buyer_id", "product_id"}))
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    private int quantity;

    protected CartItem() {}

    CartItem(Long buyerId, Long productId) {
        this.buyerId = buyerId;
        this.productId = productId;
    }

    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    void setQuantity(int quantity) { this.quantity = quantity; }
}
