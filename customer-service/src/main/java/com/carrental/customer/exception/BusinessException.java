package com.carrental.customer.exception;

/** Violation d'une règle métier (ex : plus d'exemplaire disponible). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
