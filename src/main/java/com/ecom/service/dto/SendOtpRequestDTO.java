package com.ecom.service.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class SendOtpRequestDTO {

    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email should be valid")
    private String email;

    public SendOtpRequestDTO() {}

    public SendOtpRequestDTO(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
