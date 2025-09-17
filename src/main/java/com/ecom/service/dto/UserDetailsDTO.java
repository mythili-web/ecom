package com.ecom.service.dto;

import com.ecom.domain.enumeration.Gender;
import java.io.Serializable;
import java.time.LocalDate;
import javax.validation.constraints.*;

/**
 * A DTO for user details combining User and UserProfile information.
 */
public class UserDetailsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "{NotBlank.UserDetailsDTO.firstName}")
    @Size(max = 50, message = "{Size.UserDetailsDTO.firstName}")
    private String firstName;

    @NotBlank(message = "{NotBlank.UserDetailsDTO.lastName}")
    @Size(max = 50, message = "{Size.UserDetailsDTO.lastName}")
    private String lastName;

    private String emailId;
    private String imageUrl;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private Gender gender;

    public UserDetailsDTO() {
        // Empty constructor needed for Jackson.
    }

    public UserDetailsDTO(
        String firstName,
        String lastName,
        String emailId,
        String imageUrl,
        String phoneNumber,
        LocalDate dateOfBirth,
        Gender gender
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.emailId = emailId;
        this.imageUrl = imageUrl;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    @Override
    public String toString() {
        return (
            "UserDetailsDTO{" +
            "firstName='" +
            firstName +
            '\'' +
            ", lastName='" +
            lastName +
            '\'' +
            ", emailId='" +
            emailId +
            '\'' +
            ", imageUrl='" +
            imageUrl +
            '\'' +
            ", phoneNumber='" +
            phoneNumber +
            '\'' +
            ", dateOfBirth=" +
            dateOfBirth +
            ", gender=" +
            gender +
            '}'
        );
    }
}
