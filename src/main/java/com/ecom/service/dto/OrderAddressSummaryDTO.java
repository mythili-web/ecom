package com.ecom.service.dto;

import com.ecom.domain.enumeration.AddressType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.NotNull;

/**
 * A simplified DTO for {@link com.ecom.domain.OrderAddress} entity used in Order responses.
 * This DTO excludes the order field to prevent circular references.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderAddressSummaryDTO implements Serializable {

    private Long id;

    @NotNull
    private AddressType type;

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
        if (!(o instanceof OrderAddressSummaryDTO)) {
            return false;
        }

        OrderAddressSummaryDTO orderAddressDTO = (OrderAddressSummaryDTO) o;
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
        return "OrderAddressSummaryDTO{" +
            "id=" + getId() +
            ", type='" + getType() + "'" +
            ", userAddress=" + getUserAddress() +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
