package com.ecom.service.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class VerifyOtpRequestDTO {

    @NotNull(message = "{NotNull.VerifyOtpRequestDTO.id}")
    private Long id;

    @NotBlank(message = "{NotBlank.VerifyOtpRequestDTO.email}")
    @Email(message = "{Email.VerifyOtpRequestDTO.email}")
    private String email;

    @NotBlank(message = "{NotBlank.VerifyOtpRequestDTO.otp}")
    private String otp;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }
}
