package com.ecom.domain.enumeration;

/**
 * The OrderStatus enumeration.
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    PARTIALLY_PROCESSING,
    PARTIALLY_FULFILLED,
    SHIPPED,
    PARTIALLY_SHIPPED,
    DELIVERED,
    PARTIALLY_DELIVERED,
    CANCELLED,
    PARTIALLY_CANCELLED,
    RETURNED,
    REFUNDED,
}
