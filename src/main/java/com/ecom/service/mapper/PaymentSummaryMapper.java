package com.ecom.service.mapper;

import com.ecom.domain.Payment;
import com.ecom.service.dto.PaymentSummaryDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Payment} and its summary DTO {@link PaymentSummaryDTO}.
 * This mapper excludes the order field to prevent circular references.
 */
@Mapper(componentModel = "spring")
public interface PaymentSummaryMapper extends EntityMapper<PaymentSummaryDTO, Payment> {
    @Mapping(target = "paymentType", source = "paymentMethodType.name")
    PaymentSummaryDTO toDto(Payment s);

    Payment toEntity(PaymentSummaryDTO paymentSummaryDTO);
}
