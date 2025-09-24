package com.ecom.service.dto;

import java.util.List;

public class ProductPLPDTO {

    public Long id;
    public String name;
    public Boolean productAvailability;
    public Integer totalReviews;
    public Double basePrice;
    public Double discountPrice;
    public String currency;
    public String mediaUrl;
    // Average rating of the product (nullable)
    public Double averageRating;
}
