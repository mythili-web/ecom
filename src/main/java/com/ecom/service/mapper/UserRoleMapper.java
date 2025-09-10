package com.ecom.service.mapper;

import com.ecom.domain.Role;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.domain.UserRole;
import com.ecom.service.dto.RoleDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import com.ecom.service.dto.UserRoleDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserRole} and its DTO {@link UserRoleDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserRoleMapper extends EntityMapper<UserRoleDTO, UserRole> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "assignedBy", source = "assignedBy", qualifiedByName = "userId")
    @Mapping(target = "suspendedBy", source = "suspendedBy", qualifiedByName = "userId")
    @Mapping(target = "approvedBy", source = "approvedBy", qualifiedByName = "userId")
    @Mapping(target = "revokedBy", source = "revokedBy", qualifiedByName = "userId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    @Mapping(target = "role", source = "role", qualifiedByName = "roleId")
    UserRoleDTO toDto(UserRole s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("roleId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    RoleDTO toDtoRoleId(Role role);
}
