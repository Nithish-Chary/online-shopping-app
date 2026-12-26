package io.github.nithishchary.shop.checkout;

import java.math.BigDecimal;
import java.util.List;
import io.github.nithishchary.shop.catalog.Product;

/** Read-only values used on the cart page. */
public class CartView {
    private final List<Row> rows;
    public CartView(List<Row> rows) { this.rows = List.copyOf(rows); }
    public List<Row> getRows() { return rows; }
    public BigDecimal getTotal() {
        return rows.stream().map(Row::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public boolean isReady() {
        return !rows.isEmpty() && rows.stream().allMatch(Row::isAvailable);
    }

    public static class Row {
        private final Product product;
        private final int quantity;

        public Row(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public BigDecimal getAmount() { return product.getPrice().multiply(BigDecimal.valueOf(quantity)); }
        public boolean isAvailable() {
            return product.isActive() && product.getStockQuantity() >= quantity;
        }
    }
}
