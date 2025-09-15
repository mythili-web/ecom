package com.ecom.util;

import com.ecom.config.Constants;
import com.ecom.service.dto.ApiResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Utility class for application helper methods
 */
public class AppHelperUtil {

    private AppHelperUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Prepare success response with custom message and status code
     *
     * @param statusCode HTTP status code
     * @param response   Response object
     * @return ResponseEntity with success response
     */
    public static ResponseEntity<Object> prepareSuccessResponse(int statusCode, Object response) {
        ApiResponseDTO apiResponse = new ApiResponseDTO(Constants.SUCCESS_MSG, statusCode, response);
        return new ResponseEntity<>(apiResponse, HttpStatus.valueOf(statusCode));
    }

    /**
     * Prepare error response with custom message and status code
     *
     * @param statusCode HTTP status code
     * @param response   Response object
     * @return ResponseEntity with error response
     */
    public static ResponseEntity<Object> prepareErrorResponse(int statusCode, Object response) {
        ApiResponseDTO apiResponse = new ApiResponseDTO(Constants.FAILURE_MSG, statusCode, response);
        return new ResponseEntity<>(apiResponse, HttpStatus.valueOf(statusCode));
    }
}
