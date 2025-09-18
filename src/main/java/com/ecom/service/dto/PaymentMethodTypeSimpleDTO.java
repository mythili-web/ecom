package com.ecom.service.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * A simplified DTO for PaymentMethodType with id, name, and image URLs.
 */
public class PaymentMethodTypeSimpleDTO implements Serializable {

    private Long id;

    private String name;

    private String logoUrl;

    private String iconUrl;

    public PaymentMethodTypeSimpleDTO() {}

    public PaymentMethodTypeSimpleDTO(Long id, String name, String logoUrl, String iconUrl) {
        this.id = id;
        this.name = name;
        this.logoUrl = logoUrl;
        this.iconUrl = iconUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentMethodTypeSimpleDTO that = (PaymentMethodTypeSimpleDTO) o;
        return Objects.equals(id, that.id) && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return (
            "PaymentMethodTypeSimpleDTO{" +
            "id=" +
            id +
            ", name='" +
            name +
            '\'' +
            ", logoUrl='" +
            logoUrl +
            '\'' +
            ", iconUrl='" +
            iconUrl +
            '\'' +
            '}'
        );
    }
}
