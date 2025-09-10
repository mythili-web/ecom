package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.ProductAvailability;
import com.ecom.repository.ProductAvailabilityRepository;
import com.ecom.repository.search.ProductAvailabilitySearchRepository;
import com.ecom.service.criteria.ProductAvailabilityCriteria;
import com.ecom.service.dto.ProductAvailabilityDTO;
import com.ecom.service.mapper.ProductAvailabilityMapper;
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
 * Service for executing complex queries for {@link ProductAvailability} entities in the database.
 * The main input is a {@link ProductAvailabilityCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link ProductAvailabilityDTO} or a {@link Page} of {@link ProductAvailabilityDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ProductAvailabilityQueryService extends QueryService<ProductAvailability> {

    private final Logger log = LoggerFactory.getLogger(ProductAvailabilityQueryService.class);

    private final ProductAvailabilityRepository productAvailabilityRepository;

    private final ProductAvailabilityMapper productAvailabilityMapper;

    private final ProductAvailabilitySearchRepository productAvailabilitySearchRepository;

    public ProductAvailabilityQueryService(
        ProductAvailabilityRepository productAvailabilityRepository,
        ProductAvailabilityMapper productAvailabilityMapper,
        ProductAvailabilitySearchRepository productAvailabilitySearchRepository
    ) {
        this.productAvailabilityRepository = productAvailabilityRepository;
        this.productAvailabilityMapper = productAvailabilityMapper;
        this.productAvailabilitySearchRepository = productAvailabilitySearchRepository;
    }

    /**
     * Return a {@link List} of {@link ProductAvailabilityDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<ProductAvailabilityDTO> findByCriteria(ProductAvailabilityCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<ProductAvailability> specification = createSpecification(criteria);
        return productAvailabilityMapper.toDto(productAvailabilityRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link ProductAvailabilityDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductAvailabilityDTO> findByCriteria(ProductAvailabilityCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ProductAvailability> specification = createSpecification(criteria);
        return productAvailabilityRepository.findAll(specification, page).map(productAvailabilityMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ProductAvailabilityCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<ProductAvailability> specification = createSpecification(criteria);
        return productAvailabilityRepository.count(specification);
    }

    /**
     * Function to convert {@link ProductAvailabilityCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<ProductAvailability> createSpecification(ProductAvailabilityCriteria criteria) {
        Specification<ProductAvailability> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), ProductAvailability_.id));
            }
            if (criteria.getIsAvailable() != null) {
                specification = specification.and(buildSpecification(criteria.getIsAvailable(), ProductAvailability_.isAvailable));
            }
            if (criteria.getAvailableFromDate() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getAvailableFromDate(), ProductAvailability_.availableFromDate));
            }
            if (criteria.getAvailableToDate() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getAvailableToDate(), ProductAvailability_.availableToDate));
            }
            if (criteria.getIsShippingAllowed() != null) {
                specification =
                    specification.and(buildSpecification(criteria.getIsShippingAllowed(), ProductAvailability_.isShippingAllowed));
            }
            if (criteria.getIsCodAllowed() != null) {
                specification = specification.and(buildSpecification(criteria.getIsCodAllowed(), ProductAvailability_.isCodAllowed));
            }
            if (criteria.getDeliveryTime() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getDeliveryTime(), ProductAvailability_.deliveryTime));
            }
            if (criteria.getShippingCost() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getShippingCost(), ProductAvailability_.shippingCost));
            }
            if (criteria.getFreeShippingThreshold() != null) {
                specification =
                    specification.and(
                        buildRangeSpecification(criteria.getFreeShippingThreshold(), ProductAvailability_.freeShippingThreshold)
                    );
            }
            if (criteria.getTaxRate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getTaxRate(), ProductAvailability_.taxRate));
            }
            if (criteria.getCustomDuty() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCustomDuty(), ProductAvailability_.customDuty));
            }
            if (criteria.getImportRestrictions() != null) {
                specification =
                    specification.and(buildStringSpecification(criteria.getImportRestrictions(), ProductAvailability_.importRestrictions));
            }
            if (criteria.getCreatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedDate(), ProductAvailability_.createdDate));
            }
            if (criteria.getModifiedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getModifiedDate(), ProductAvailability_.modifiedDate));
            }
            if (criteria.getVariantId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getVariantId(),
                            root -> root.join(ProductAvailability_.variant, JoinType.LEFT).get(ProductVariant_.id)
                        )
                    );
            }
            if (criteria.getCreatedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCreatedById(),
                            root -> root.join(ProductAvailability_.createdBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getModifiedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getModifiedById(),
                            root -> root.join(ProductAvailability_.modifiedBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getProductId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getProductId(),
                            root -> root.join(ProductAvailability_.product, JoinType.LEFT).get(Product_.id)
                        )
                    );
            }
            if (criteria.getCountryId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCountryId(),
                            root -> root.join(ProductAvailability_.country, JoinType.LEFT).get(Country_.id)
                        )
                    );
            }
            if (criteria.getStateId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getStateId(),
                            root -> root.join(ProductAvailability_.state, JoinType.LEFT).get(State_.id)
                        )
                    );
            }
            if (criteria.getCityId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getCityId(), root -> root.join(ProductAvailability_.city, JoinType.LEFT).get(City_.id))
                    );
            }
        }
        return specification;
    }
}
