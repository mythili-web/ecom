package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.ProductPrice;
import com.ecom.repository.ProductPriceRepository;
import com.ecom.repository.search.ProductPriceSearchRepository;
import com.ecom.service.criteria.ProductPriceCriteria;
import com.ecom.service.dto.ProductPriceDTO;
import com.ecom.service.mapper.ProductPriceMapper;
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
 * Service for executing complex queries for {@link ProductPrice} entities in the database.
 * The main input is a {@link ProductPriceCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link ProductPriceDTO} or a {@link Page} of {@link ProductPriceDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ProductPriceQueryService extends QueryService<ProductPrice> {

    private final Logger log = LoggerFactory.getLogger(ProductPriceQueryService.class);

    private final ProductPriceRepository productPriceRepository;

    private final ProductPriceMapper productPriceMapper;

    private final ProductPriceSearchRepository productPriceSearchRepository;

    public ProductPriceQueryService(
        ProductPriceRepository productPriceRepository,
        ProductPriceMapper productPriceMapper,
        ProductPriceSearchRepository productPriceSearchRepository
    ) {
        this.productPriceRepository = productPriceRepository;
        this.productPriceMapper = productPriceMapper;
        this.productPriceSearchRepository = productPriceSearchRepository;
    }

    /**
     * Return a {@link List} of {@link ProductPriceDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<ProductPriceDTO> findByCriteria(ProductPriceCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<ProductPrice> specification = createSpecification(criteria);
        return productPriceMapper.toDto(productPriceRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link ProductPriceDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductPriceDTO> findByCriteria(ProductPriceCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ProductPrice> specification = createSpecification(criteria);
        return productPriceRepository.findAll(specification, page).map(productPriceMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ProductPriceCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<ProductPrice> specification = createSpecification(criteria);
        return productPriceRepository.count(specification);
    }

    /**
     * Function to convert {@link ProductPriceCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<ProductPrice> createSpecification(ProductPriceCriteria criteria) {
        Specification<ProductPrice> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), ProductPrice_.id));
            }
            if (criteria.getBasePrice() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getBasePrice(), ProductPrice_.basePrice));
            }
            if (criteria.getSalePrice() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getSalePrice(), ProductPrice_.salePrice));
            }
            if (criteria.getCurrency() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCurrency(), ProductPrice_.currency));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), ProductPrice_.isActive));
            }
            if (criteria.getStartDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getStartDate(), ProductPrice_.startDate));
            }
            if (criteria.getEndDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getEndDate(), ProductPrice_.endDate));
            }
            if (criteria.getPriceType() != null) {
                specification = specification.and(buildSpecification(criteria.getPriceType(), ProductPrice_.priceType));
            }
            if (criteria.getMinimumQuantity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getMinimumQuantity(), ProductPrice_.minimumQuantity));
            }
            if (criteria.getMaximumQuantity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getMaximumQuantity(), ProductPrice_.maximumQuantity));
            }
            if (criteria.getCreatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedDate(), ProductPrice_.createdDate));
            }
            if (criteria.getModifiedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getModifiedDate(), ProductPrice_.modifiedDate));
            }
            if (criteria.getVariantId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getVariantId(),
                            root -> root.join(ProductPrice_.variant, JoinType.LEFT).get(ProductVariant_.id)
                        )
                    );
            }
            if (criteria.getCreatedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCreatedById(),
                            root -> root.join(ProductPrice_.createdBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getModifiedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getModifiedById(),
                            root -> root.join(ProductPrice_.modifiedBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getProductId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getProductId(),
                            root -> root.join(ProductPrice_.product, JoinType.LEFT).get(Product_.id)
                        )
                    );
            }
            if (criteria.getCountryId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCountryId(),
                            root -> root.join(ProductPrice_.country, JoinType.LEFT).get(Country_.id)
                        )
                    );
            }
            if (criteria.getStateId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getStateId(), root -> root.join(ProductPrice_.state, JoinType.LEFT).get(State_.id))
                    );
            }
        }
        return specification;
    }
}
