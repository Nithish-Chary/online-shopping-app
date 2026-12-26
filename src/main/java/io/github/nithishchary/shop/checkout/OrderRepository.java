package io.github.nithishchary.shop.checkout;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByBuyerIdOrderByIdDesc(Long buyerId);
    List<OrderEntity> findAllByOrderByIdDesc();
}
