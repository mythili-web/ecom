package com.ecom.service.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class SendOtpRequestDTO {

    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "OTP purpose must not be blank")
    private String otpPurpose;

    public SendOtpRequestDTO() {}

    public SendOtpRequestDTO(String email) {
        this.email = email;
    }

    public SendOtpRequestDTO(String email, String otpPurpose) {
        this.email = email;
        this.otpPurpose = otpPurpose;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtpPurpose() {
        return otpPurpose;
    }

    public void setOtpPurpose(String otpPurpose) {
        this.otpPurpose = otpPurpose;
    }
}
