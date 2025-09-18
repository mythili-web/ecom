package com.ecom.service.dto;

import com.ecom.domain.enumeration.AddressType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.NotNull;

/**
 * A DTO for the {@link com.ecom.domain.OrderAddress} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderAddressDTO implements Serializable {

    private Long id;

    @NotNull
    private AddressType type;

    // contact/address snapshot fields removed; reference UserAddress instead

    private CityDTO city;

    private StateDTO state;

    private CountryDTO country;

    private PincodeDTO pincode;

    private OrderDTO order;

    private UserAddressDTO userAddress;
    private Instant createdDate;
    private Instant modifiedDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AddressType getType() {
        return type;
    }

    public void setType(AddressType type) {
        this.type = type;
    }

    public CityDTO getCity() {
        return city;
    }

    public void setCity(CityDTO city) {
        this.city = city;
    }

    public StateDTO getState() {
        return state;
    }

    public void setState(StateDTO state) {
        this.state = state;
    }

    public CountryDTO getCountry() {
        return country;
    }

    public void setCountry(CountryDTO country) {
        this.country = country;
    }

    public PincodeDTO getPincode() {
        return pincode;
    }

    public void setPincode(PincodeDTO pincode) {
        this.pincode = pincode;
    }

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    public UserAddressDTO getUserAddress() {
        return userAddress;
    }

    public void setUserAddress(UserAddressDTO userAddress) {
        this.userAddress = userAddress;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderAddressDTO)) {
            return false;
        }

        OrderAddressDTO orderAddressDTO = (OrderAddressDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, orderAddressDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderAddressDTO{" +
            "id=" + getId() +
            ", type='" + getType() + "'" +
            ", userAddress=" + getUserAddress() +
            ", city=" + getCity() +
            ", state=" + getState() +
            ", country=" + getCountry() +
            ", pincode=" + getPincode() +
            ", order=" + getOrder() +
            "}";
    }
}
