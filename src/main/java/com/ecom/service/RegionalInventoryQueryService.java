package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.RegionalInventory;
import com.ecom.repository.RegionalInventoryRepository;
import com.ecom.repository.search.RegionalInventorySearchRepository;
import com.ecom.service.criteria.RegionalInventoryCriteria;
import com.ecom.service.dto.RegionalInventoryDTO;
import com.ecom.service.mapper.RegionalInventoryMapper;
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
 * Service for executing complex queries for {@link RegionalInventory} entities in the database.
 * The main input is a {@link RegionalInventoryCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link RegionalInventoryDTO} or a {@link Page} of {@link RegionalInventoryDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class RegionalInventoryQueryService extends QueryService<RegionalInventory> {

    private final Logger log = LoggerFactory.getLogger(RegionalInventoryQueryService.class);

    private final RegionalInventoryRepository regionalInventoryRepository;

    private final RegionalInventoryMapper regionalInventoryMapper;

    private final RegionalInventorySearchRepository regionalInventorySearchRepository;

    public RegionalInventoryQueryService(
        RegionalInventoryRepository regionalInventoryRepository,
        RegionalInventoryMapper regionalInventoryMapper,
        RegionalInventorySearchRepository regionalInventorySearchRepository
    ) {
        this.regionalInventoryRepository = regionalInventoryRepository;
        this.regionalInventoryMapper = regionalInventoryMapper;
        this.regionalInventorySearchRepository = regionalInventorySearchRepository;
    }

    /**
     * Return a {@link List} of {@link RegionalInventoryDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<RegionalInventoryDTO> findByCriteria(RegionalInventoryCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<RegionalInventory> specification = createSpecification(criteria);
        return regionalInventoryMapper.toDto(regionalInventoryRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link RegionalInventoryDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<RegionalInventoryDTO> findByCriteria(RegionalInventoryCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<RegionalInventory> specification = createSpecification(criteria);
        return regionalInventoryRepository.findAll(specification, page).map(regionalInventoryMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(RegionalInventoryCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<RegionalInventory> specification = createSpecification(criteria);
        return regionalInventoryRepository.count(specification);
    }

    /**
     * Function to convert {@link RegionalInventoryCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<RegionalInventory> createSpecification(RegionalInventoryCriteria criteria) {
        Specification<RegionalInventory> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), RegionalInventory_.id));
            }
            if (criteria.getSku() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSku(), RegionalInventory_.sku));
            }
            if (criteria.getQuantity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getQuantity(), RegionalInventory_.quantity));
            }
            if (criteria.getReservedQuantity() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getReservedQuantity(), RegionalInventory_.reservedQuantity));
            }
            if (criteria.getAvailableQuantity() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getAvailableQuantity(), RegionalInventory_.availableQuantity));
            }
            if (criteria.getInTransitQuantity() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getInTransitQuantity(), RegionalInventory_.inTransitQuantity));
            }
            if (criteria.getReorderLevel() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getReorderLevel(), RegionalInventory_.reorderLevel));
            }
            if (criteria.getMaxStockLevel() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getMaxStockLevel(), RegionalInventory_.maxStockLevel));
            }
            if (criteria.getSafetyStock() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getSafetyStock(), RegionalInventory_.safetyStock));
            }
            if (criteria.getLeadTime() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLeadTime(), RegionalInventory_.leadTime));
            }
            if (criteria.getLastRestockedAt() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getLastRestockedAt(), RegionalInventory_.lastRestockedAt));
            }
            if (criteria.getLastSoldAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLastSoldAt(), RegionalInventory_.lastSoldAt));
            }
            if (criteria.getWarehouseCode() != null) {
                specification = specification.and(buildStringSpecification(criteria.getWarehouseCode(), RegionalInventory_.warehouseCode));
            }
            if (criteria.getBinLocation() != null) {
                specification = specification.and(buildStringSpecification(criteria.getBinLocation(), RegionalInventory_.binLocation));
            }
            if (criteria.getBatchNumber() != null) {
                specification = specification.and(buildStringSpecification(criteria.getBatchNumber(), RegionalInventory_.batchNumber));
            }
            if (criteria.getExpiryDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getExpiryDate(), RegionalInventory_.expiryDate));
            }
            if (criteria.getCostPrice() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCostPrice(), RegionalInventory_.costPrice));
            }
            if (criteria.getSupplierLeadTime() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getSupplierLeadTime(), RegionalInventory_.supplierLeadTime));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), RegionalInventory_.isActive));
            }
            if (criteria.getVariantId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getVariantId(),
                            root -> root.join(RegionalInventory_.variant, JoinType.LEFT).get(ProductVariant_.id)
                        )
                    );
            }
            if (criteria.getProductId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getProductId(),
                            root -> root.join(RegionalInventory_.product, JoinType.LEFT).get(Product_.id)
                        )
                    );
            }
            if (criteria.getStateId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getStateId(), root -> root.join(RegionalInventory_.state, JoinType.LEFT).get(State_.id))
                    );
            }
            if (criteria.getCityId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getCityId(), root -> root.join(RegionalInventory_.city, JoinType.LEFT).get(City_.id))
                    );
            }
        }
        return specification;
    }
}
