package com.ecom.service.mapper;

import com.ecom.domain.UserAddress;
import com.ecom.service.dto.UserAddressSummaryDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserAddress} and its summary DTO {@link UserAddressSummaryDTO}.
 * This mapper excludes user information for security reasons.
 */
@Mapper(componentModel = "spring")
public interface UserAddressSummaryMapper extends EntityMapper<UserAddressSummaryDTO, UserAddress> {
    UserAddressSummaryDTO toDto(UserAddress s);
}
