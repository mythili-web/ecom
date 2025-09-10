package com.ecom.service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VendorAddressMapperTest {

    private VendorAddressMapper vendorAddressMapper;

    @BeforeEach
    public void setUp() {
        vendorAddressMapper = new VendorAddressMapperImpl();
    }
}
