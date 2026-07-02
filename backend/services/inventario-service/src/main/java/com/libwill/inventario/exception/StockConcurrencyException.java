package com.libwill.inventario.exception;

public class StockConcurrencyException extends RuntimeException {

    public StockConcurrencyException(String message, Throwable cause) {
        super(message, cause);
    }
}
