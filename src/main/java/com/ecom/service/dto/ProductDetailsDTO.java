package com.ecom.service.dto;

import java.util.List;

public class ProductDetailsDTO {

    public Long id;
    public String name;
    public String description;
    public String shortDescription;
    public Integer minimumQuantity;
    public Integer maximumQuantity;
    public String stockStatus;
    public Integer totalReviews;
    public Double averageRating;
    public Double basePrice;
    public Double discountPrice;
    public String currency;
    public List<MediaDTO> media;

    public static class MediaDTO {

        public String mediaType;
        public String mediaUrl;
        public Boolean isMain;
    }
}
