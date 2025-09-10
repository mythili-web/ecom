package com.ecom.service.mapper;

import com.ecom.domain.ChatSession;
import com.ecom.domain.SupportAgent;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.ChatSessionDTO;
import com.ecom.service.dto.SupportAgentDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ChatSession} and its DTO {@link ChatSessionDTO}.
 */
@Mapper(componentModel = "spring")
public interface ChatSessionMapper extends EntityMapper<ChatSessionDTO, ChatSession> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "customer", source = "customer", qualifiedByName = "userProfileId")
    @Mapping(target = "agent", source = "agent", qualifiedByName = "supportAgentId")
    ChatSessionDTO toDto(ChatSession s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("supportAgentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportAgentDTO toDtoSupportAgentId(SupportAgent supportAgent);
}
