package com.ecom.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShipmentTrackingTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShipmentTracking.class);
        ShipmentTracking shipmentTracking1 = new ShipmentTracking();
        shipmentTracking1.setId(1L);
        ShipmentTracking shipmentTracking2 = new ShipmentTracking();
        shipmentTracking2.setId(shipmentTracking1.getId());
        assertThat(shipmentTracking1).isEqualTo(shipmentTracking2);
        shipmentTracking2.setId(2L);
        assertThat(shipmentTracking1).isNotEqualTo(shipmentTracking2);
        shipmentTracking1.setId(null);
        assertThat(shipmentTracking1).isNotEqualTo(shipmentTracking2);
    }
}
