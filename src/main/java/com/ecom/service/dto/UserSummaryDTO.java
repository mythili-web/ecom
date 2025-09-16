package com.ecom.service.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * Minimal DTO for exposing a user's public summary in responses.
 */
public class UserSummaryDTO implements Serializable {

    private Long id;

    private String formattedPhoneNumber;

    private String profilePicture;

    private String primaryRole;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFormattedPhoneNumber() {
        return formattedPhoneNumber;
    }

    public void setFormattedPhoneNumber(String formattedPhoneNumber) {
        this.formattedPhoneNumber = formattedPhoneNumber;
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }

    public String getPrimaryRole() {
        return primaryRole;
    }

    public void setPrimaryRole(String primaryRole) {
        this.primaryRole = primaryRole;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserSummaryDTO)) return false;
        UserSummaryDTO that = (UserSummaryDTO) o;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return (
            "UserSummaryDTO{" +
            "id=" +
            id +
            ", formattedPhoneNumber='" +
            formattedPhoneNumber +
            '\'' +
            ", profilePicture='" +
            profilePicture +
            '\'' +
            ", primaryRole='" +
            primaryRole +
            '\'' +
            '}'
        );
    }
}
