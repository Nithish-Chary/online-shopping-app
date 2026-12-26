package io.github.nithishchary.shop.checkout;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.github.nithishchary.shop.ShopException;
import io.github.nithishchary.shop.account.*;
import io.github.nithishchary.shop.catalog.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final AccountRepository accounts;
    private final ProductRepository products;
    private final CartRepository carts;
    private final OrderRepository orders;

    public OrderService(AccountRepository accounts, ProductRepository products,
                        CartRepository carts, OrderRepository orders) {
        this.accounts = accounts;
        this.products = products;
        this.carts = carts;
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public CartView cart(Long buyerId) {
        List<CartItem> items = carts.findByBuyerIdOrderByProductId(buyerId);
        Map<Long, Product> catalog = products.findAllById(items.stream().map(CartItem::getProductId).toList())
                .stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        return new CartView(items.stream().map(item ->
                new CartView.Row(catalog.get(item.getProductId()), item.getQuantity())).toList());
    }

    @Transactional
    public void add(String email, Long productId, int quantity) {
        Long buyer = lockCustomer(email);
        CartItem item = carts.findByBuyerIdAndProductId(buyer, productId)
                .orElseGet(() -> new CartItem(buyer, productId));
        if (quantity < 1 || quantity > 99) throw new ShopException("Choose between 1 and 99 units.");
        int combined = item.getQuantity() + quantity;
        lockProduct(productId).ensureAvailable(combined);
        item.setQuantity(combined);
        carts.save(item);
    }

    @Transactional
    public void update(String email, Long productId, int quantity) {
        CartItem item = existingItem(lockCustomer(email), productId);
        lockProduct(productId).ensureAvailable(quantity);
        item.setQuantity(quantity);
    }

    @Transactional
    public void remove(String email, Long productId) {
        carts.delete(existingItem(lockCustomer(email), productId));
    }

    @Transactional
    public OrderEntity checkout(String email, BigDecimal displayedTotal) {
        // Serialize changes to one cart. A repeated checkout sees an empty cart.
        Long buyer = lockCustomer(email);
        List<CartItem> items = carts.findByBuyerIdOrderByProductId(buyer);
        if (items.isEmpty()) throw new ShopException("Your cart is empty. Add a product first.");

        // Every checkout locks in product ID order, even when two customers buy the same items.
        List<OrderLine> lines = new ArrayList<>();
        for (CartItem item : items) {
            Product product = lockProduct(item.getProductId());
            product.sell(item.getQuantity());
            lines.add(new OrderLine(product, item.getQuantity()));
        }

        OrderEntity order = new OrderEntity(buyer, lines);
        // Calculate the amount here. The browser value only detects an outdated cart.
        if (displayedTotal == null || order.getTotalAmount().compareTo(displayedTotal) != 0) {
            throw new ShopException("Your cart total changed. Review the updated price and try again.");
        }
        orders.save(order);
        carts.deleteAll(items);
        return order;
    }

    private Long lockCustomer(String email) {
        return accounts.lockByEmail(email).filter(a -> a.isEnabled() && a.getRole() == Role.CUSTOMER)
                .orElseThrow(() -> new ShopException("Sign in as a customer.")).getId();
    }

    private Product lockProduct(Long id) {
        return products.lockById(id).orElseThrow(() -> new ShopException("Product unavailable."));
    }

    private CartItem existingItem(Long buyer, Long product) {
        return carts.findByBuyerIdAndProductId(buyer, product)
                .orElseThrow(() -> new ShopException("This item is no longer in your cart."));
    }
}
