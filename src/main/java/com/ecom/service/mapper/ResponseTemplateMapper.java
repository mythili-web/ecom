package com.ecom.service.mapper;

import com.ecom.domain.ResponseTemplate;
import com.ecom.domain.User;
import com.ecom.service.dto.ResponseTemplateDTO;
import com.ecom.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ResponseTemplate} and its DTO {@link ResponseTemplateDTO}.
 */
@Mapper(componentModel = "spring")
public interface ResponseTemplateMapper extends EntityMapper<ResponseTemplateDTO, ResponseTemplate> {
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userId")
    @Mapping(target = "modifiedBy", source = "modifiedBy", qualifiedByName = "userId")
    ResponseTemplateDTO toDto(ResponseTemplate s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);
}
