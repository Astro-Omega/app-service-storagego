package com.parallex.storagego.exception;

/**
 * Excepción cuando no hay suficiente stock
 */
public class InsufficientStockException extends BusinessException {

    private final Integer requiredQuantity;
    private final Integer availableQuantity;

    public InsufficientStockException(String productName, Integer required, Integer available) {
        super("INSUFFICIENT_STOCK",
                String.format("Stock insuficiente para %s. Se requieren %d pero solo hay %d disponibles",
                        productName, required, available));
        this.requiredQuantity = required;
        this.availableQuantity = available;
    }

    public Integer getRequiredQuantity() {
        return requiredQuantity;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }
}

