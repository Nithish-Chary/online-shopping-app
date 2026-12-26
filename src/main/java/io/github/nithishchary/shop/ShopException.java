package io.github.nithishchary.shop;

/** A business rule the user can correct. Messages never include database details. */
public class ShopException extends RuntimeException {
    public ShopException(String message) {
        super(message);
    }
}
