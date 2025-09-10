package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShipmentTrackingMapperTest {

    private ShipmentTrackingMapper shipmentTrackingMapper;

    @BeforeEach
    public void setUp() {
        shipmentTrackingMapper = new ShipmentTrackingMapperImpl();
    }
}
