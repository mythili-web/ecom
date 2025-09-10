package com.ecom.service.mapper;

import com.ecom.domain.SupportTicket;
import com.ecom.domain.TicketEscalation;
import com.ecom.domain.User;
import com.ecom.service.dto.SupportTicketDTO;
import com.ecom.service.dto.TicketEscalationDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TicketEscalation} and its DTO {@link TicketEscalationDTO}.
 */
@Mapper(componentModel = "spring")
public interface TicketEscalationMapper extends EntityMapper<TicketEscalationDTO, TicketEscalation> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "escalatedByUser", source = "escalatedByUser", qualifiedByName = "userId")
    @Mapping(target = "acknowledgedByUser", source = "acknowledgedByUser", qualifiedByName = "userId")
    @Mapping(target = "ticket", source = "ticket", qualifiedByName = "supportTicketId")
    TicketEscalationDTO toDto(TicketEscalation s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("supportTicketId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportTicketDTO toDtoSupportTicketId(SupportTicket supportTicket);
}
