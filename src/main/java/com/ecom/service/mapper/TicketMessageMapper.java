package com.ecom.service.mapper;

import com.ecom.domain.SupportTicket;
import com.ecom.domain.TicketMessage;
import com.ecom.domain.User;
import com.ecom.service.dto.SupportTicketDTO;
import com.ecom.service.dto.TicketMessageDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TicketMessage} and its DTO {@link TicketMessageDTO}.
 */
@Mapper(componentModel = "spring")
public interface TicketMessageMapper extends EntityMapper<TicketMessageDTO, TicketMessage> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "sender", source = "sender", qualifiedByName = "userId")
    @Mapping(target = "editedByUser", source = "editedByUser", qualifiedByName = "userId")
    @Mapping(target = "ticket", source = "ticket", qualifiedByName = "supportTicketId")
    TicketMessageDTO toDto(TicketMessage s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("supportTicketId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportTicketDTO toDtoSupportTicketId(SupportTicket supportTicket);
}
