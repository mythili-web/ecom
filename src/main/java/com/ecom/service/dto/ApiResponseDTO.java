package com.ecom.service.dto;

import java.io.Serializable;

/**
 * A DTO for API responses.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ApiResponseDTO implements Serializable {

    private String message;
    private int statusCode;
    private Object output;

    public ApiResponseDTO() {}

    public ApiResponseDTO(String message, int statusCode, Object output) {
        this.message = message;
        this.statusCode = statusCode;
        this.output = output;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public Object getOutput() {
        return output;
    }

    public void setOutput(Object output) {
        this.output = output;
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ApiResponseDTO{" +
            "message='" + getMessage() + "'" +
            ", statusCode=" + getStatusCode() +
            ", output=" + getOutput() +
            "}";
    }
}
