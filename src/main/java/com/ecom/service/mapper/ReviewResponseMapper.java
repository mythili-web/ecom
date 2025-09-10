package com.ecom.service.mapper;

import com.ecom.domain.Review;
import com.ecom.domain.ReviewResponse;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.ReviewDTO;
import com.ecom.service.dto.ReviewResponseDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ReviewResponse} and its DTO {@link ReviewResponseDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReviewResponseMapper extends EntityMapper<ReviewResponseDTO, ReviewResponse> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "review", source = "review", qualifiedByName = "reviewId")
    ReviewResponseDTO toDto(ReviewResponse s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("reviewId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ReviewDTO toDtoReviewId(Review review);
}
