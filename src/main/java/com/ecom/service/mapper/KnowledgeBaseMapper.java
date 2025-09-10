package com.ecom.service.mapper;

import com.ecom.domain.KnowledgeBase;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.KnowledgeBaseDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link KnowledgeBase} and its DTO {@link KnowledgeBaseDTO}.
 */
@Mapper(componentModel = "spring")
public interface KnowledgeBaseMapper extends EntityMapper<KnowledgeBaseDTO, KnowledgeBase> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "author", source = "author", qualifiedByName = "userProfileId")
    @Mapping(target = "reviewer", source = "reviewer", qualifiedByName = "userProfileId")
    KnowledgeBaseDTO toDto(KnowledgeBase s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
