package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.ShippingMethod;
import com.ecom.repository.ShippingMethodRepository;
import com.ecom.repository.search.ShippingMethodSearchRepository;
import com.ecom.service.criteria.ShippingMethodCriteria;
import com.ecom.service.dto.ShippingMethodDTO;
import com.ecom.service.mapper.ShippingMethodMapper;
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
 * Service for executing complex queries for {@link ShippingMethod} entities in the database.
 * The main input is a {@link ShippingMethodCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link ShippingMethodDTO} or a {@link Page} of {@link ShippingMethodDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ShippingMethodQueryService extends QueryService<ShippingMethod> {

    private final Logger log = LoggerFactory.getLogger(ShippingMethodQueryService.class);

    private final ShippingMethodRepository shippingMethodRepository;

    private final ShippingMethodMapper shippingMethodMapper;

    private final ShippingMethodSearchRepository shippingMethodSearchRepository;

    public ShippingMethodQueryService(
        ShippingMethodRepository shippingMethodRepository,
        ShippingMethodMapper shippingMethodMapper,
        ShippingMethodSearchRepository shippingMethodSearchRepository
    ) {
        this.shippingMethodRepository = shippingMethodRepository;
        this.shippingMethodMapper = shippingMethodMapper;
        this.shippingMethodSearchRepository = shippingMethodSearchRepository;
    }

    /**
     * Return a {@link List} of {@link ShippingMethodDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<ShippingMethodDTO> findByCriteria(ShippingMethodCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<ShippingMethod> specification = createSpecification(criteria);
        return shippingMethodMapper.toDto(shippingMethodRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link ShippingMethodDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ShippingMethodDTO> findByCriteria(ShippingMethodCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ShippingMethod> specification = createSpecification(criteria);
        return shippingMethodRepository.findAll(specification, page).map(shippingMethodMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ShippingMethodCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<ShippingMethod> specification = createSpecification(criteria);
        return shippingMethodRepository.count(specification);
    }

    /**
     * Function to convert {@link ShippingMethodCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<ShippingMethod> createSpecification(ShippingMethodCriteria criteria) {
        Specification<ShippingMethod> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), ShippingMethod_.id));
            }
            if (criteria.getName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getName(), ShippingMethod_.name));
            }
            if (criteria.getCode() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCode(), ShippingMethod_.code));
            }
            if (criteria.getDescription() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDescription(), ShippingMethod_.description));
            }
            if (criteria.getCarrier() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCarrier(), ShippingMethod_.carrier));
            }
            if (criteria.getDeliveryTime() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDeliveryTime(), ShippingMethod_.deliveryTime));
            }
            if (criteria.getTrackingRequired() != null) {
                specification = specification.and(buildSpecification(criteria.getTrackingRequired(), ShippingMethod_.trackingRequired));
            }
            if (criteria.getSignatureRequired() != null) {
                specification = specification.and(buildSpecification(criteria.getSignatureRequired(), ShippingMethod_.signatureRequired));
            }
            if (criteria.getInsuranceAvailable() != null) {
                specification = specification.and(buildSpecification(criteria.getInsuranceAvailable(), ShippingMethod_.insuranceAvailable));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), ShippingMethod_.isActive));
            }
            if (criteria.getSortOrder() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getSortOrder(), ShippingMethod_.sortOrder));
            }
            if (criteria.getEstimatedMinDays() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getEstimatedMinDays(), ShippingMethod_.estimatedMinDays));
            }
            if (criteria.getEstimatedMaxDays() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getEstimatedMaxDays(), ShippingMethod_.estimatedMaxDays));
            }
            if (criteria.getIsDefault() != null) {
                specification = specification.and(buildSpecification(criteria.getIsDefault(), ShippingMethod_.isDefault));
            }
            if (criteria.getAvailableForCod() != null) {
                specification = specification.and(buildSpecification(criteria.getAvailableForCod(), ShippingMethod_.availableForCod));
            }
            if (criteria.getMaxWeight() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getMaxWeight(), ShippingMethod_.maxWeight));
            }
            if (criteria.getMaxDimensions() != null) {
                specification = specification.and(buildStringSpecification(criteria.getMaxDimensions(), ShippingMethod_.maxDimensions));
            }
            if (criteria.getServiceLevel() != null) {
                specification = specification.and(buildSpecification(criteria.getServiceLevel(), ShippingMethod_.serviceLevel));
            }
            if (criteria.getCreatedAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedAt(), ShippingMethod_.createdAt));
            }
            if (criteria.getUpdatedAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUpdatedAt(), ShippingMethod_.updatedAt));
            }
            if (criteria.getRatesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getRatesId(),
                            root -> root.join(ShippingMethod_.rates, JoinType.LEFT).get(ShippingRate_.id)
                        )
                    );
            }
            if (criteria.getCountryId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCountryId(),
                            root -> root.join(ShippingMethod_.country, JoinType.LEFT).get(Country_.id)
                        )
                    );
            }
        }
        return specification;
    }
}
