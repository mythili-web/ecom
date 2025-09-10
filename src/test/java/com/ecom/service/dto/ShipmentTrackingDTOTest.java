package com.ecom.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecom.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShipmentTrackingDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShipmentTrackingDTO.class);
        ShipmentTrackingDTO shipmentTrackingDTO1 = new ShipmentTrackingDTO();
        shipmentTrackingDTO1.setId(1L);
        ShipmentTrackingDTO shipmentTrackingDTO2 = new ShipmentTrackingDTO();
        assertThat(shipmentTrackingDTO1).isNotEqualTo(shipmentTrackingDTO2);
        shipmentTrackingDTO2.setId(shipmentTrackingDTO1.getId());
        assertThat(shipmentTrackingDTO1).isEqualTo(shipmentTrackingDTO2);
        shipmentTrackingDTO2.setId(2L);
        assertThat(shipmentTrackingDTO1).isNotEqualTo(shipmentTrackingDTO2);
        shipmentTrackingDTO1.setId(null);
        assertThat(shipmentTrackingDTO1).isNotEqualTo(shipmentTrackingDTO2);
    }
}
