package com.ecom.service.mapper;

import com.ecom.domain.Order;
import com.ecom.domain.Product;
import com.ecom.domain.SupportAgent;
import com.ecom.domain.SupportTeam;
import com.ecom.domain.SupportTicket;
import com.ecom.domain.User;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.OrderDTO;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.SupportAgentDTO;
import com.ecom.service.dto.SupportTeamDTO;
import com.ecom.service.dto.SupportTicketDTO;
import com.ecom.service.dto.UserDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SupportTicket} and its DTO {@link SupportTicketDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupportTicketMapper extends EntityMapper<SupportTicketDTO, SupportTicket> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "assignedAgent", source = "assignedAgent", qualifiedByName = "supportAgentId")
    @Mapping(target = "assignedTeam", source = "assignedTeam", qualifiedByName = "supportTeamId")
    @Mapping(target = "customer", source = "customer", qualifiedByName = "userProfileId")
    @Mapping(target = "product", source = "product", qualifiedByName = "productId")
    @Mapping(target = "order", source = "order", qualifiedByName = "orderId")
    SupportTicketDTO toDto(SupportTicket s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("supportAgentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportAgentDTO toDtoSupportAgentId(SupportAgent supportAgent);

    @Named("supportTeamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportTeamDTO toDtoSupportTeamId(SupportTeam supportTeam);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);

    @Named("productId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProductDTO toDtoProductId(Product product);

    @Named("orderId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OrderDTO toDtoOrderId(Order order);
}
