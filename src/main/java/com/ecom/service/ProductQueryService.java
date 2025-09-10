package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.Product;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.search.ProductSearchRepository;
import com.ecom.service.criteria.ProductCriteria;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.mapper.ProductMapper;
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
 * Service for executing complex queries for {@link Product} entities in the database.
 * The main input is a {@link ProductCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link ProductDTO} or a {@link Page} of {@link ProductDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ProductQueryService extends QueryService<Product> {

    private final Logger log = LoggerFactory.getLogger(ProductQueryService.class);

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    private final ProductSearchRepository productSearchRepository;

    public ProductQueryService(
        ProductRepository productRepository,
        ProductMapper productMapper,
        ProductSearchRepository productSearchRepository
    ) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productSearchRepository = productSearchRepository;
    }

    /**
     * Return a {@link List} of {@link ProductDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> findByCriteria(ProductCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<Product> specification = createSpecification(criteria);
        return productMapper.toDto(productRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link ProductDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> findByCriteria(ProductCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Product> specification = createSpecification(criteria);
        return productRepository.findAll(specification, page).map(productMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ProductCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<Product> specification = createSpecification(criteria);
        return productRepository.count(specification);
    }

    /**
     * Function to convert {@link ProductCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Product> createSpecification(ProductCriteria criteria) {
        Specification<Product> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), Product_.id));
            }
            if (criteria.getName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getName(), Product_.name));
            }
            if (criteria.getShortDescription() != null) {
                specification = specification.and(buildStringSpecification(criteria.getShortDescription(), Product_.shortDescription));
            }
            if (criteria.getSku() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSku(), Product_.sku));
            }
            if (criteria.getBarcode() != null) {
                specification = specification.and(buildStringSpecification(criteria.getBarcode(), Product_.barcode));
            }
            if (criteria.getPrice() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getPrice(), Product_.price));
            }
            if (criteria.getDiscountPrice() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getDiscountPrice(), Product_.discountPrice));
            }
            if (criteria.getWeight() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getWeight(), Product_.weight));
            }
            if (criteria.getDimensions() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDimensions(), Product_.dimensions));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), Product_.isActive));
            }
            if (criteria.getIsFeatured() != null) {
                specification = specification.and(buildSpecification(criteria.getIsFeatured(), Product_.isFeatured));
            }
            if (criteria.getIsDigital() != null) {
                specification = specification.and(buildSpecification(criteria.getIsDigital(), Product_.isDigital));
            }
            if (criteria.getIsVirtual() != null) {
                specification = specification.and(buildSpecification(criteria.getIsVirtual(), Product_.isVirtual));
            }
            if (criteria.getAllowBackorder() != null) {
                specification = specification.and(buildSpecification(criteria.getAllowBackorder(), Product_.allowBackorder));
            }
            if (criteria.getTrackQuantity() != null) {
                specification = specification.and(buildSpecification(criteria.getTrackQuantity(), Product_.trackQuantity));
            }
            if (criteria.getMinimumQuantity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getMinimumQuantity(), Product_.minimumQuantity));
            }
            if (criteria.getMaximumQuantity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getMaximumQuantity(), Product_.maximumQuantity));
            }
            if (criteria.getStockStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getStockStatus(), Product_.stockStatus));
            }
            if (criteria.getVisibility() != null) {
                specification = specification.and(buildSpecification(criteria.getVisibility(), Product_.visibility));
            }
            if (criteria.getMetaTitle() != null) {
                specification = specification.and(buildStringSpecification(criteria.getMetaTitle(), Product_.metaTitle));
            }
            if (criteria.getMetaDescription() != null) {
                specification = specification.and(buildStringSpecification(criteria.getMetaDescription(), Product_.metaDescription));
            }
            if (criteria.getMetaKeywords() != null) {
                specification = specification.and(buildStringSpecification(criteria.getMetaKeywords(), Product_.metaKeywords));
            }
            if (criteria.getTags() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTags(), Product_.tags));
            }
            if (criteria.getAverageRating() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getAverageRating(), Product_.averageRating));
            }
            if (criteria.getTotalReviews() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getTotalReviews(), Product_.totalReviews));
            }
            if (criteria.getTotalSales() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getTotalSales(), Product_.totalSales));
            }
            if (criteria.getCreatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedDate(), Product_.createdDate));
            }
            if (criteria.getModifiedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getModifiedDate(), Product_.modifiedDate));
            }
            if (criteria.getMediaId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getMediaId(), root -> root.join(Product_.media, JoinType.LEFT).get(ProductMedia_.id))
                    );
            }
            if (criteria.getVariantsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getVariantsId(),
                            root -> root.join(Product_.variants, JoinType.LEFT).get(ProductVariant_.id)
                        )
                    );
            }
            if (criteria.getAttributesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAttributesId(),
                            root -> root.join(Product_.attributes, JoinType.LEFT).get(ProductAttribute_.id)
                        )
                    );
            }
            if (criteria.getInventoriesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getInventoriesId(),
                            root -> root.join(Product_.inventories, JoinType.LEFT).get(Inventory_.id)
                        )
                    );
            }
            if (criteria.getPricesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getPricesId(), root -> root.join(Product_.prices, JoinType.LEFT).get(ProductPrice_.id))
                    );
            }
            if (criteria.getAvailabilitiesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAvailabilitiesId(),
                            root -> root.join(Product_.availabilities, JoinType.LEFT).get(ProductAvailability_.id)
                        )
                    );
            }
            if (criteria.getRegionalInventoriesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getRegionalInventoriesId(),
                            root -> root.join(Product_.regionalInventories, JoinType.LEFT).get(RegionalInventory_.id)
                        )
                    );
            }
            if (criteria.getReviewsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getReviewsId(), root -> root.join(Product_.reviews, JoinType.LEFT).get(Review_.id))
                    );
            }
            if (criteria.getCartItemsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCartItemsId(),
                            root -> root.join(Product_.cartItems, JoinType.LEFT).get(CartItem_.id)
                        )
                    );
            }
            if (criteria.getWishlistItemsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getWishlistItemsId(),
                            root -> root.join(Product_.wishlistItems, JoinType.LEFT).get(WishlistItem_.id)
                        )
                    );
            }
            if (criteria.getSupportTicketsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getSupportTicketsId(),
                            root -> root.join(Product_.supportTickets, JoinType.LEFT).get(SupportTicket_.id)
                        )
                    );
            }
            if (criteria.getCreatedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getCreatedById(), root -> root.join(Product_.createdBy, JoinType.LEFT).get(User_.id))
                    );
            }
            if (criteria.getModifiedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getModifiedById(), root -> root.join(Product_.modifiedBy, JoinType.LEFT).get(User_.id))
                    );
            }
            if (criteria.getCategoryId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getCategoryId(), root -> root.join(Product_.category, JoinType.LEFT).get(Category_.id))
                    );
            }
            if (criteria.getVendorId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getVendorId(), root -> root.join(Product_.vendor, JoinType.LEFT).get(Vendor_.id))
                    );
            }
        }
        return specification;
    }
}
