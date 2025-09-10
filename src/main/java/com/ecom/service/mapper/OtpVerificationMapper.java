package com.ecom.service.mapper;

import com.ecom.domain.Country;
import com.ecom.domain.OtpVerification;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.CountryDTO;
import com.ecom.service.dto.OtpVerificationDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OtpVerification} and its DTO {@link OtpVerificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface OtpVerificationMapper extends EntityMapper<OtpVerificationDTO, OtpVerification> {
    @Mapping(target = "country", source = "country", qualifiedByName = "countryId")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    OtpVerificationDTO toDto(OtpVerification s);

    @Named("countryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CountryDTO toDtoCountryId(Country country);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
