package com.ecom.service.mapper;

import com.ecom.domain.SupportAgent;
import com.ecom.domain.SupportTeam;
import com.ecom.domain.User;
import com.ecom.service.dto.SupportAgentDTO;
import com.ecom.service.dto.SupportTeamDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SupportAgent} and its DTO {@link SupportAgentDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupportAgentMapper extends EntityMapper<SupportAgentDTO, SupportAgent> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "team", source = "team", qualifiedByName = "supportTeamId")
    SupportAgentDTO toDto(SupportAgent s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    @Named("supportTeamId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportTeamDTO toDtoSupportTeamId(SupportTeam supportTeam);
}
