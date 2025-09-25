package com.ecom.service.dto;

import java.io.Serializable;
import java.time.Instant;

/**
 * A DTO for vendor user responses combining User and Vendor data.
 */
public class VendorUserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    // From User table
    private Long userId;

    // From Vendor table
    private String name;
    private String companyName;
    private String email;
    private String phone;
    private Boolean isActive;
    private Instant joinedDate;
    private Instant lastActiveDate;

    public VendorUserDTO() {}

    public VendorUserDTO(
        Long userId,
        String name,
        String companyName,
        String email,
        String phone,
        Boolean isActive,
        Instant joinedDate,
        Instant lastActiveDate
    ) {
        this.userId = userId;
        this.name = name;
        this.companyName = companyName;
        this.email = email;
        this.phone = phone;
        this.isActive = isActive;
        this.joinedDate = joinedDate;
        this.lastActiveDate = lastActiveDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(Instant joinedDate) {
        this.joinedDate = joinedDate;
    }

    public Instant getLastActiveDate() {
        return lastActiveDate;
    }

    public void setLastActiveDate(Instant lastActiveDate) {
        this.lastActiveDate = lastActiveDate;
    }

    @Override
    public String toString() {
        return (
            "VendorUserDTO{" +
            "userId=" +
            userId +
            ", name='" +
            name +
            '\'' +
            ", companyName='" +
            companyName +
            '\'' +
            ", email='" +
            email +
            '\'' +
            ", phone='" +
            phone +
            '\'' +
            ", isActive=" +
            isActive +
            ", joinedDate=" +
            joinedDate +
            ", lastActiveDate=" +
            lastActiveDate +
            '}'
        );
    }
}
