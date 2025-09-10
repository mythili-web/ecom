package com.ecom.service.mapper;

import com.ecom.domain.SupportTeam;
import com.ecom.domain.User;
import com.ecom.service.dto.SupportTeamDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SupportTeam} and its DTO {@link SupportTeamDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupportTeamMapper extends EntityMapper<SupportTeamDTO, SupportTeam> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    SupportTeamDTO toDto(SupportTeam s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);
}
