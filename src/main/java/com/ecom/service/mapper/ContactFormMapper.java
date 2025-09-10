package com.ecom.service.mapper;

import com.ecom.domain.ContactForm;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.ContactFormDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ContactForm} and its DTO {@link ContactFormDTO}.
 */
@Mapper(componentModel = "spring")
public interface ContactFormMapper extends EntityMapper<ContactFormDTO, ContactForm> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "assignedToUser", source = "assignedToUser", qualifiedByName = "userProfileId")
    ContactFormDTO toDto(ContactForm s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
