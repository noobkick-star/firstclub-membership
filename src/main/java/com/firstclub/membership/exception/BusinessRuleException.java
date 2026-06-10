package com.firstclub.membership.exception;

/** Thrown when a request is well-formed but violates a domain rule. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
