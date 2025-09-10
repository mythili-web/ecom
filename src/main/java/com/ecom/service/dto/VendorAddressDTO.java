package com.ecom.service.dto;

import com.ecom.domain.enumeration.AddressType;
import java.io.Serializable;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.VendorAddress} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class VendorAddressDTO implements Serializable {

    private Long id;

    @NotNull
    private AddressType addressType;

    @NotNull
    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    private Boolean isDefault;

    private CityDTO city;

    private StateDTO state;

    private CountryDTO country;

    private PincodeDTO pincode;

    private VendorDTO vendor;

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

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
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

    public VendorDTO getVendor() {
        return vendor;
    }

    public void setVendor(VendorDTO vendor) {
        this.vendor = vendor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VendorAddressDTO)) {
            return false;
        }

        VendorAddressDTO vendorAddressDTO = (VendorAddressDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, vendorAddressDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "VendorAddressDTO{" +
            "id=" + getId() +
            ", addressType='" + getAddressType() + "'" +
            ", addressLine1='" + getAddressLine1() + "'" +
            ", addressLine2='" + getAddressLine2() + "'" +
            ", isDefault='" + getIsDefault() + "'" +
            ", city=" + getCity() +
            ", state=" + getState() +
            ", country=" + getCountry() +
            ", pincode=" + getPincode() +
            ", vendor=" + getVendor() +
            "}";
    }
}
