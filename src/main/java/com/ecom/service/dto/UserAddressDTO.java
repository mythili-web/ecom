package com.ecom.service.dto;

import com.ecom.domain.enumeration.AddressType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.UserAddress} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserAddressDTO implements Serializable {

    private Long id;

    @NotNull(message = "{NotNull.UserAddressDTO.addressType}")
    private AddressType addressType;

    @NotNull(message = "{NotNull.UserAddressDTO.addressLine1}")
    @Size(max = 255, message = "{Size.UserAddressDTO.addressLine1}")
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @Size(max = 100)
    private String landmark;

    private Double latitude;

    private Double longitude;

    @NotNull(message = "{NotNull.UserAddressDTO.isDefault}")
    private Boolean isDefault;

    private Boolean isActive;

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
    private String CountryStr;

    @NotNull(message = "{NotNull.UserAddressDTO.phoneNumberStr}")
    @Size(max = 20, message = "{Size.UserAddressDTO.phoneNumberStr}")
    private String phoneNumberStr;

    @NotNull(message = "{NotNull.UserAddressDTO.name}")
    @Size(max = 255, message = "{Size.UserAddressDTO.name}")
    private String name;

    private Instant createdDate;

    private Instant modifiedDate;

    private CityDTO city;

    private StateDTO state;

    private CountryDTO country;

    private PincodeDTO pincode;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private UserProfileDTO user;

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

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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
        return CountryStr;
    }

    public void setCountryStr(String CountryStr) {
        this.CountryStr = CountryStr;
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

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserAddressDTO)) {
            return false;
        }

        UserAddressDTO userAddressDTO = (UserAddressDTO) o;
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
        return "UserAddressDTO{" +
            "id=" + getId() +
            ", addressType='" + getAddressType() + "'" +
            ", addressLine1='" + getAddressLine1() + "'" +
            ", addressLine2='" + getAddressLine2() + "'" +
            ", landmark='" + getLandmark() + "'" +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            ", isDefault='" + getIsDefault() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", cityStr='" + getCityStr() + "'" +
            ", stateStr='" + getStateStr() + "'" +
            ", pincodeStr='" + getPincodeStr() + "'" +
            ", CountryStr='" + getCountryStr() + "'" +
            ", phoneNumberStr='" + getPhoneNumberStr() + "'" +
            ", name='" + getName() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", city=" + getCity() +
            ", state=" + getState() +
            ", country=" + getCountry() +
            ", pincode=" + getPincode() +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", user=" + getUser() +
            "}";
    }
}
