package com.ecom.service.mapper;

import com.ecom.domain.Banner;
import com.ecom.domain.Category;
import com.ecom.service.dto.BannerDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Banner} and its DTO {@link BannerDTO}.
 */
@Mapper(componentModel = "spring")
public interface BannerMapper extends EntityMapper<BannerDTO, Banner> {
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    BannerDTO toDto(Banner banner);

    @Mapping(target = "category", source = "categoryId", qualifiedByName = "categoryId")
    Banner toEntity(BannerDTO bannerDTO);

    @Named("categoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "categoryId")
    Category toEntityCategory(Long categoryId);
}
