package com.ecom.service.mapper;

import com.ecom.domain.Vendor;
import com.ecom.service.dto.VendorDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Vendor} and its DTO {@link VendorDTO}.
 */
@Mapper(componentModel = "spring")
public interface VendorMapper extends EntityMapper<VendorDTO, Vendor> {
    @Mapping(target = "userProfileId", source = "userProfile.id")
    VendorDTO toDto(Vendor s);

    @Mapping(target = "userProfile.id", source = "userProfileId")
    Vendor toEntity(VendorDTO vendorDTO);
}
