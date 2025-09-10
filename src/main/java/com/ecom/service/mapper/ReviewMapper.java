package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.Product;
import com.ecom.domain.Review;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ReviewDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Review} and its DTO {@link ReviewDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReviewMapper extends EntityMapper<ReviewDTO, Review> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    ReviewDTO toDto(Review s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);
}
