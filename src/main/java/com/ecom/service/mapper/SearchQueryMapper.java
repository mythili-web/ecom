package com.ecom.service.mapper;

import com.ecom.domain.SearchQuery;
import com.ecom.domain.UserProfile;
import com.ecom.service.dto.SearchQueryDTO;
import com.ecom.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SearchQuery} and its DTO {@link SearchQueryDTO}.
 */
@Mapper(componentModel = "spring")
public interface SearchQueryMapper extends EntityMapper<SearchQueryDTO, SearchQuery> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userProfileId")
    SearchQueryDTO toDto(SearchQuery s);

    @Named("userProfileId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserProfileDTO toDtoUserProfileId(UserProfile userProfile);
}
