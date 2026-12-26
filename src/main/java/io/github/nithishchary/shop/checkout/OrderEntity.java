package io.github.nithishchary.shop.checkout;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import jakarta.persistence.*;

@Entity
@Table(name = "shop_orders")
public class OrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long buyerId;
    @Column(nullable = false)
    private Instant orderedAt;
    @Column(precision = 16, scale = 2, nullable = false)
    private BigDecimal totalAmount;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_position")
    private List<OrderLine> lines = new ArrayList<>();

    protected OrderEntity() {}

    OrderEntity(Long buyerId, List<OrderLine> lines) {
        this.buyerId = buyerId;
        orderedAt = Instant.now();
        this.lines.addAll(lines);
        totalAmount = lines.stream().map(OrderLine::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public Long getBuyerId() { return buyerId; }
    public List<OrderLine> getLines() { return Collections.unmodifiableList(lines); }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getOrderDate() {
        return DateTimeFormatter.ofPattern("MMM d, uuuu · HH:mm 'UTC'", Locale.US)
                .withZone(ZoneOffset.UTC).format(orderedAt);
    }
}
