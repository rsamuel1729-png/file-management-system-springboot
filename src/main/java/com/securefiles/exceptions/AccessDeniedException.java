package com.securefiles.exceptions;

@SuppressWarnings("serial")
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
