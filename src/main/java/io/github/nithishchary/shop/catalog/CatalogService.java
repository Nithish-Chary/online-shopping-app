package io.github.nithishchary.shop.catalog;

import java.math.BigDecimal;
import java.util.*;
import io.github.nithishchary.shop.ShopException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {
    private final ProductRepository products;

    public CatalogService(ProductRepository products) { this.products = products; }

    public List<Product> search(String query, String category, String sort) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        Comparator<Product> order = switch (sort) {
            case "low" -> Comparator.comparing(Product::getPrice);
            case "high" -> Comparator.comparing(Product::getPrice).reversed();
            default -> Comparator.comparing(Product::getId);
        };
        return products.findByActiveTrueOrderByIdAsc().stream()
                .filter(p -> category.isBlank() || p.getCategory().equals(category))
                .filter(p -> p.getProductName().toLowerCase(Locale.ROOT).contains(term))
                .sorted(order).toList();
    }

    @Transactional
    public void save(Long vendorId, Long id, String category, String name, String description,
                     BigDecimal price, int stock, Long revision) {
        if (id == null) {
            products.save(new Product(vendorId, category, name, description, price, stock, 0));
        } else {
            Product product = ownedProduct(vendorId, id, revision);
            product.revise(category, name, description, price, stock);
        }
    }

    @Transactional
    public void setListing(Long vendorId, Long id, boolean active, Long revision) {
        ownedProduct(vendorId, id, revision).setActive(active);
    }

    private Product ownedProduct(Long vendorId, Long id, Long revision) {
        Product product = products.lockById(id)
                .filter(p -> p.getVendorId().equals(vendorId))
                .orElseThrow(() -> new ShopException("This listing is unavailable."));
        if (!product.getRevision().equals(revision)) {
            throw new ShopException("Stock or product details changed. Review the current listing and try again.");
        }
        return product;
    }
}
