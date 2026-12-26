package io.github.nithishchary.shop.checkout;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByBuyerIdAndProductId(Long buyer, Long product);
    List<CartItem> findByBuyerIdOrderByProductId(Long buyer);
}
