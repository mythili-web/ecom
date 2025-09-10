package com.ecom.service.mapper;

import com.ecom.domain.Notification;
import com.ecom.domain.UserProfile;
import com.ecom.domain.Vendor;
import com.ecom.service.dto.NotificationDTO;
import com.ecom.service.dto.UserProfileDTO;
import com.ecom.service.dto.VendorDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Notification} and its DTO {@link NotificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface NotificationMapper extends EntityMapper<NotificationDTO, Notification> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "vendor", source = "vendor", qualifiedByName = "vendorId")
    NotificationDTO toDto(Notification s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("vendorId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    VendorDTO toDtoVendorId(Vendor vendor);
}
