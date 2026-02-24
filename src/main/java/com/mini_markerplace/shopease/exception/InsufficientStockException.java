package com.mini_markerplace.shopease.exception;

/**
 * Thrown when a buyer attempts to order more units than are currently in stock.
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
