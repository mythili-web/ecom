package com.ecom.service.dto;

import java.io.Serializable;

public class OtpSendResponseDTO implements Serializable {

    private Long id;
    private String message;

    public OtpSendResponseDTO() {}

    public OtpSendResponseDTO(Long id, String message) {
        this.id = id;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
