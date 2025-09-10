package com.ecom.service.mapper;

import com.ecom.domain.ChatMessage;
import com.ecom.domain.ChatSession;
import com.ecom.domain.User;
import com.ecom.service.dto.ChatMessageDTO;
import com.ecom.service.dto.ChatSessionDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ChatMessage} and its DTO {@link ChatMessageDTO}.
 */
@Mapper(componentModel = "spring")
public interface ChatMessageMapper extends EntityMapper<ChatMessageDTO, ChatMessage> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "sender", source = "sender", qualifiedByName = "userId")
    @Mapping(target = "session", source = "session", qualifiedByName = "chatSessionId")
    ChatMessageDTO toDto(ChatMessage s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("chatSessionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ChatSessionDTO toDtoChatSessionId(ChatSession chatSession);
}
