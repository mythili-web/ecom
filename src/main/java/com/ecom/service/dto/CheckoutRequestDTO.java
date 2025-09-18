package com.ecom.service.dto;

import java.io.Serializable;
import javax.validation.constraints.NotNull;

/**
 * A DTO for checkout request.
 */
public class CheckoutRequestDTO implements Serializable {

    @NotNull(message = "{NotNull.CheckoutRequestDTO.addressId}")
    private Long addressId;

    @NotNull(message = "{NotNull.CheckoutRequestDTO.paymentMethodTypeId}")
    private Long paymentMethodTypeId;

    @NotNull(message = "{NotNull.CheckoutRequestDTO.countryId}")
    private Long countryId;

    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public Long getPaymentMethodTypeId() {
        return paymentMethodTypeId;
    }

    public void setPaymentMethodTypeId(Long paymentMethodTypeId) {
        this.paymentMethodTypeId = paymentMethodTypeId;
    }

    public Long getCountryId() {
        return countryId;
    }

    public void setCountryId(Long countryId) {
        this.countryId = countryId;
    }
}
