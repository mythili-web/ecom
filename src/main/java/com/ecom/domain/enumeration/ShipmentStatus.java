package com.ecom.domain.enumeration;

/**
 * The ShipmentStatus enumeration.
 */
public enum ShipmentStatus {
    PENDING,
    LABEL_CREATED,
    PICKED_UP,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    DELIVERY_ATTEMPTED,
    FAILED_DELIVERY,
    RETURNED_TO_SENDER,
    CANCELLED,
    EXCEPTION,
    LOST,
    DAMAGED,
}
