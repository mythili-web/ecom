package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.Shipment;
import com.ecom.repository.ShipmentRepository;
import com.ecom.repository.search.ShipmentSearchRepository;
import com.ecom.service.criteria.ShipmentCriteria;
import com.ecom.service.dto.ShipmentDTO;
import com.ecom.service.mapper.ShipmentMapper;
import java.util.List;
import javax.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Shipment} entities in the database.
 * The main input is a {@link ShipmentCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link ShipmentDTO} or a {@link Page} of {@link ShipmentDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ShipmentQueryService extends QueryService<Shipment> {

    private final Logger log = LoggerFactory.getLogger(ShipmentQueryService.class);

    private final ShipmentRepository shipmentRepository;

    private final ShipmentMapper shipmentMapper;

    private final ShipmentSearchRepository shipmentSearchRepository;

    public ShipmentQueryService(
        ShipmentRepository shipmentRepository,
        ShipmentMapper shipmentMapper,
        ShipmentSearchRepository shipmentSearchRepository
    ) {
        this.shipmentRepository = shipmentRepository;
        this.shipmentMapper = shipmentMapper;
        this.shipmentSearchRepository = shipmentSearchRepository;
    }

    /**
     * Return a {@link List} of {@link ShipmentDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<ShipmentDTO> findByCriteria(ShipmentCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<Shipment> specification = createSpecification(criteria);
        return shipmentMapper.toDto(shipmentRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link ShipmentDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ShipmentDTO> findByCriteria(ShipmentCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Shipment> specification = createSpecification(criteria);
        return shipmentRepository.findAll(specification, page).map(shipmentMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ShipmentCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<Shipment> specification = createSpecification(criteria);
        return shipmentRepository.count(specification);
    }

    /**
     * Function to convert {@link ShipmentCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Shipment> createSpecification(ShipmentCriteria criteria) {
        Specification<Shipment> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), Shipment_.id));
            }
            if (criteria.getTrackingNumber() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTrackingNumber(), Shipment_.trackingNumber));
            }
            if (criteria.getCarrier() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCarrier(), Shipment_.carrier));
            }
            if (criteria.getCarrierService() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCarrierService(), Shipment_.carrierService));
            }
            if (criteria.getStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getStatus(), Shipment_.status));
            }
            if (criteria.getShippedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getShippedDate(), Shipment_.shippedDate));
            }
            if (criteria.getEstimatedDeliveryDate() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getEstimatedDeliveryDate(), Shipment_.estimatedDeliveryDate));
            }
            if (criteria.getActualDeliveryDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getActualDeliveryDate(), Shipment_.actualDeliveryDate));
            }
            if (criteria.getWeight() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getWeight(), Shipment_.weight));
            }
            if (criteria.getDimensions() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDimensions(), Shipment_.dimensions));
            }
            if (criteria.getPackageCount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getPackageCount(), Shipment_.packageCount));
            }
            if (criteria.getShippingCost() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getShippingCost(), Shipment_.shippingCost));
            }
            if (criteria.getInsuranceValue() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getInsuranceValue(), Shipment_.insuranceValue));
            }
            if (criteria.getCodAmount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCodAmount(), Shipment_.codAmount));
            }
            if (criteria.getDeliveryInstructions() != null) {
                specification =
                    specification.and(buildStringSpecification(criteria.getDeliveryInstructions(), Shipment_.deliveryInstructions));
            }
            if (criteria.getPickupLocation() != null) {
                specification = specification.and(buildStringSpecification(criteria.getPickupLocation(), Shipment_.pickupLocation));
            }
            if (criteria.getDeliveryLocation() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDeliveryLocation(), Shipment_.deliveryLocation));
            }
            if (criteria.getDeliveredTo() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDeliveredTo(), Shipment_.deliveredTo));
            }
            if (criteria.getDeliverySignature() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDeliverySignature(), Shipment_.deliverySignature));
            }
            if (criteria.getFailureReason() != null) {
                specification = specification.and(buildStringSpecification(criteria.getFailureReason(), Shipment_.failureReason));
            }
            if (criteria.getReturnToSender() != null) {
                specification = specification.and(buildSpecification(criteria.getReturnToSender(), Shipment_.returnToSender));
            }
            if (criteria.getCreatedAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedAt(), Shipment_.createdAt));
            }
            if (criteria.getUpdatedAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUpdatedAt(), Shipment_.updatedAt));
            }
            if (criteria.getTrackingUpdatesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getTrackingUpdatesId(),
                            root -> root.join(Shipment_.trackingUpdates, JoinType.LEFT).get(ShipmentTracking_.id)
                        )
                    );
            }
            if (criteria.getDeliveryAttemptsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getDeliveryAttemptsId(),
                            root -> root.join(Shipment_.deliveryAttempts, JoinType.LEFT).get(DeliveryAttempt_.id)
                        )
                    );
            }
            if (criteria.getShippingMethodId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getShippingMethodId(),
                            root -> root.join(Shipment_.shippingMethod, JoinType.LEFT).get(ShippingMethod_.id)
                        )
                    );
            }
            if (criteria.getOrderItemId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getOrderItemId(),
                            root -> root.join(Shipment_.orderItem, JoinType.LEFT).get(OrderItem_.id)
                        )
                    );
            }
            if (criteria.getQuantity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getQuantity(), Shipment_.quantity));
            }
            if (criteria.getShippedQuantity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getShippedQuantity(), Shipment_.shippedQuantity));
            }
        }
        return specification;
    }
}
