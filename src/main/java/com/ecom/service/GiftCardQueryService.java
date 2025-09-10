package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.GiftCard;
import com.ecom.repository.GiftCardRepository;
import com.ecom.repository.search.GiftCardSearchRepository;
import com.ecom.service.criteria.GiftCardCriteria;
import com.ecom.service.dto.GiftCardDTO;
import com.ecom.service.mapper.GiftCardMapper;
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
 * Service for executing complex queries for {@link GiftCard} entities in the database.
 * The main input is a {@link GiftCardCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link GiftCardDTO} or a {@link Page} of {@link GiftCardDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class GiftCardQueryService extends QueryService<GiftCard> {

    private final Logger log = LoggerFactory.getLogger(GiftCardQueryService.class);

    private final GiftCardRepository giftCardRepository;

    private final GiftCardMapper giftCardMapper;

    private final GiftCardSearchRepository giftCardSearchRepository;

    public GiftCardQueryService(
        GiftCardRepository giftCardRepository,
        GiftCardMapper giftCardMapper,
        GiftCardSearchRepository giftCardSearchRepository
    ) {
        this.giftCardRepository = giftCardRepository;
        this.giftCardMapper = giftCardMapper;
        this.giftCardSearchRepository = giftCardSearchRepository;
    }

    /**
     * Return a {@link List} of {@link GiftCardDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<GiftCardDTO> findByCriteria(GiftCardCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<GiftCard> specification = createSpecification(criteria);
        return giftCardMapper.toDto(giftCardRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link GiftCardDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<GiftCardDTO> findByCriteria(GiftCardCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<GiftCard> specification = createSpecification(criteria);
        return giftCardRepository.findAll(specification, page).map(giftCardMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(GiftCardCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<GiftCard> specification = createSpecification(criteria);
        return giftCardRepository.count(specification);
    }

    /**
     * Function to convert {@link GiftCardCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<GiftCard> createSpecification(GiftCardCriteria criteria) {
        Specification<GiftCard> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), GiftCard_.id));
            }
            if (criteria.getCode() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCode(), GiftCard_.code));
            }
            if (criteria.getBalance() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getBalance(), GiftCard_.balance));
            }
            if (criteria.getOriginalAmount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getOriginalAmount(), GiftCard_.originalAmount));
            }
            if (criteria.getIssuedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getIssuedDate(), GiftCard_.issuedDate));
            }
            if (criteria.getActivationDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getActivationDate(), GiftCard_.activationDate));
            }
            if (criteria.getExpiryDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getExpiryDate(), GiftCard_.expiryDate));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), GiftCard_.isActive));
            }
            if (criteria.getRecipientEmail() != null) {
                specification = specification.and(buildStringSpecification(criteria.getRecipientEmail(), GiftCard_.recipientEmail));
            }
            if (criteria.getRecipientName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getRecipientName(), GiftCard_.recipientName));
            }
            if (criteria.getRecipientPhone() != null) {
                specification = specification.and(buildStringSpecification(criteria.getRecipientPhone(), GiftCard_.recipientPhone));
            }
            if (criteria.getMessage() != null) {
                specification = specification.and(buildStringSpecification(criteria.getMessage(), GiftCard_.message));
            }
            if (criteria.getPurchaserEmail() != null) {
                specification = specification.and(buildStringSpecification(criteria.getPurchaserEmail(), GiftCard_.purchaserEmail));
            }
            if (criteria.getPurchaserName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getPurchaserName(), GiftCard_.purchaserName));
            }
            if (criteria.getPurchaserPhone() != null) {
                specification = specification.and(buildStringSpecification(criteria.getPurchaserPhone(), GiftCard_.purchaserPhone));
            }
            if (criteria.getDeliveryMethod() != null) {
                specification = specification.and(buildSpecification(criteria.getDeliveryMethod(), GiftCard_.deliveryMethod));
            }
            if (criteria.getScheduledDeliveryDate() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getScheduledDeliveryDate(), GiftCard_.scheduledDeliveryDate));
            }
            if (criteria.getIsDelivered() != null) {
                specification = specification.and(buildSpecification(criteria.getIsDelivered(), GiftCard_.isDelivered));
            }
            if (criteria.getDeliveredAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getDeliveredAt(), GiftCard_.deliveredAt));
            }
            if (criteria.getLastUsedAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLastUsedAt(), GiftCard_.lastUsedAt));
            }
            if (criteria.getUsageCount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUsageCount(), GiftCard_.usageCount));
            }
            if (criteria.getPin() != null) {
                specification = specification.and(buildStringSpecification(criteria.getPin(), GiftCard_.pin));
            }
            if (criteria.getIsRedeemable() != null) {
                specification = specification.and(buildSpecification(criteria.getIsRedeemable(), GiftCard_.isRedeemable));
            }
            if (criteria.getRestrictedCategories() != null) {
                specification =
                    specification.and(buildStringSpecification(criteria.getRestrictedCategories(), GiftCard_.restrictedCategories));
            }
            if (criteria.getMinimumOrderValue() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getMinimumOrderValue(), GiftCard_.minimumOrderValue));
            }
            if (criteria.getCreatedAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedAt(), GiftCard_.createdAt));
            }
            if (criteria.getUpdatedAt() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUpdatedAt(), GiftCard_.updatedAt));
            }
            if (criteria.getTransactionsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getTransactionsId(),
                            root -> root.join(GiftCard_.transactions, JoinType.LEFT).get(GiftCardTransaction_.id)
                        )
                    );
            }
            if (criteria.getDesignId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getDesignId(),
                            root -> root.join(GiftCard_.designs, JoinType.LEFT).get(GiftCardDesign_.id)
                        )
                    );
            }
            if (criteria.getPurchaserId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getPurchaserId(),
                            root -> root.join(GiftCard_.purchaser, JoinType.LEFT).get(UserProfile_.id)
                        )
                    );
            }
        }
        return specification;
    }
}
