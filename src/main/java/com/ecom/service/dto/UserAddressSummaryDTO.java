package com.ecom.service.dto;

import com.ecom.domain.enumeration.AddressType;
import java.io.Serializable;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A simplified DTO for {@link com.ecom.domain.UserAddress} entity used in Order responses.
 * This DTO excludes user information and unnecessary fields for security and simplicity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserAddressSummaryDTO implements Serializable {

    private Long id;

    @NotNull(message = "{NotNull.UserAddressDTO.addressType}")
    private AddressType addressType;

    @NotNull(message = "{NotNull.UserAddressDTO.addressLine1}")
    @Size(max = 255, message = "{Size.UserAddressDTO.addressLine1}")
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @NotNull(message = "{NotNull.UserAddressDTO.cityStr}")
    @Size(max = 255, message = "{Size.UserAddressDTO.cityStr}")
    private String cityStr;

    @NotNull(message = "{NotNull.UserAddressDTO.stateStr}")
    @Size(max = 255, message = "{Size.UserAddressDTO.stateStr}")
    private String stateStr;

    @NotNull(message = "{NotNull.UserAddressDTO.pincodeStr}")
    @Size(max = 20, message = "{Size.UserAddressDTO.pincodeStr}")
    private String pincodeStr;

    @NotNull(message = "{NotNull.UserAddressDTO.CountryStr}")
    @Size(max = 255, message = "{Size.UserAddressDTO.CountryStr}")
    private String countryStr;

    @NotNull(message = "{NotNull.UserAddressDTO.phoneNumberStr}")
    @Size(max = 20, message = "{Size.UserAddressDTO.phoneNumberStr}")
    private String phoneNumberStr;

    @NotNull(message = "{NotNull.UserAddressDTO.name}")
    @Size(max = 255, message = "{Size.UserAddressDTO.name}")
    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AddressType getAddressType() {
        return addressType;
    }

    public void setAddressType(AddressType addressType) {
        this.addressType = addressType;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getCityStr() {
        return cityStr;
    }

    public void setCityStr(String cityStr) {
        this.cityStr = cityStr;
    }

    public String getStateStr() {
        return stateStr;
    }

    public void setStateStr(String stateStr) {
        this.stateStr = stateStr;
    }

    public String getPincodeStr() {
        return pincodeStr;
    }

    public void setPincodeStr(String pincodeStr) {
        this.pincodeStr = pincodeStr;
    }

    public String getCountryStr() {
        return countryStr;
    }

    public void setCountryStr(String countryStr) {
        this.countryStr = countryStr;
    }

    public String getPhoneNumberStr() {
        return phoneNumberStr;
    }

    public void setPhoneNumberStr(String phoneNumberStr) {
        this.phoneNumberStr = phoneNumberStr;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserAddressSummaryDTO)) {
            return false;
        }

        UserAddressSummaryDTO userAddressDTO = (UserAddressSummaryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, userAddressDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserAddressSummaryDTO{" +
            "id=" + getId() +
            ", addressType='" + getAddressType() + "'" +
            ", addressLine1='" + getAddressLine1() + "'" +
            ", addressLine2='" + getAddressLine2() + "'" +
            ", cityStr='" + getCityStr() + "'" +
            ", stateStr='" + getStateStr() + "'" +
            ", pincodeStr='" + getPincodeStr() + "'" +
            ", countryStr='" + getCountryStr() + "'" +
            ", phoneNumberStr='" + getPhoneNumberStr() + "'" +
            ", name='" + getName() + "'" +
            "}";
    }
}
