package com.ecom.service.mapper;

import com.ecom.domain.SecurityLevel;
import com.ecom.service.dto.SecurityLevelDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SecurityLevel} and its DTO {@link SecurityLevelDTO}.
 */
@Mapper(componentModel = "spring")
public interface SecurityLevelMapper extends EntityMapper<SecurityLevelDTO, SecurityLevel> {}
