package com.example.librarymanagement.Model;

public enum ExpiryType {
    NONE,
    TIMED,
    DAILY;

    public static ExpiryType fromString(String value) {
        try {
            return ExpiryType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid expiry type: " + value);
        }
    }
}