package com.ecom.service.mapper;

import com.ecom.domain.SupportAgent;
import com.ecom.domain.SupportMetrics;
import com.ecom.domain.SupportTeam;
import com.ecom.domain.User;
import com.ecom.service.dto.SupportAgentDTO;
import com.ecom.service.dto.SupportMetricsDTO;
import com.ecom.service.dto.SupportTeamDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SupportMetrics} and its DTO {@link SupportMetricsDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupportMetricsMapper extends EntityMapper<SupportMetricsDTO, SupportMetrics> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    @Mapping(target = "agent", source = "agent", qualifiedByName = "supportAgentId")
    @Mapping(target = "team", source = "team", qualifiedByName = "supportTeamId")
    SupportMetricsDTO toDto(SupportMetrics s);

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
}
