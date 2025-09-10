package com.ecom.service.mapper;

import com.ecom.domain.FAQ;
import com.ecom.service.dto.FAQDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link FAQ} and its DTO {@link FAQDTO}.
 */
@Mapper(componentModel = "spring")
public interface FAQMapper extends EntityMapper<FAQDTO, FAQ> {}
