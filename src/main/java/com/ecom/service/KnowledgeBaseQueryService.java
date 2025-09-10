package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.KnowledgeBase;
import com.ecom.repository.KnowledgeBaseRepository;
import com.ecom.repository.search.KnowledgeBaseSearchRepository;
import com.ecom.service.criteria.KnowledgeBaseCriteria;
import com.ecom.service.dto.KnowledgeBaseDTO;
import com.ecom.service.mapper.KnowledgeBaseMapper;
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
 * Service for executing complex queries for {@link KnowledgeBase} entities in the database.
 * The main input is a {@link KnowledgeBaseCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link KnowledgeBaseDTO} or a {@link Page} of {@link KnowledgeBaseDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class KnowledgeBaseQueryService extends QueryService<KnowledgeBase> {

    private final Logger log = LoggerFactory.getLogger(KnowledgeBaseQueryService.class);

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    private final KnowledgeBaseMapper knowledgeBaseMapper;

    private final KnowledgeBaseSearchRepository knowledgeBaseSearchRepository;

    public KnowledgeBaseQueryService(
        KnowledgeBaseRepository knowledgeBaseRepository,
        KnowledgeBaseMapper knowledgeBaseMapper,
        KnowledgeBaseSearchRepository knowledgeBaseSearchRepository
    ) {
        this.knowledgeBaseRepository = knowledgeBaseRepository;
        this.knowledgeBaseMapper = knowledgeBaseMapper;
        this.knowledgeBaseSearchRepository = knowledgeBaseSearchRepository;
    }

    /**
     * Return a {@link List} of {@link KnowledgeBaseDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<KnowledgeBaseDTO> findByCriteria(KnowledgeBaseCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<KnowledgeBase> specification = createSpecification(criteria);
        return knowledgeBaseMapper.toDto(knowledgeBaseRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link KnowledgeBaseDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<KnowledgeBaseDTO> findByCriteria(KnowledgeBaseCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<KnowledgeBase> specification = createSpecification(criteria);
        return knowledgeBaseRepository.findAll(specification, page).map(knowledgeBaseMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(KnowledgeBaseCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<KnowledgeBase> specification = createSpecification(criteria);
        return knowledgeBaseRepository.count(specification);
    }

    /**
     * Function to convert {@link KnowledgeBaseCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<KnowledgeBase> createSpecification(KnowledgeBaseCriteria criteria) {
        Specification<KnowledgeBase> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), KnowledgeBase_.id));
            }
            if (criteria.getTitle() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTitle(), KnowledgeBase_.title));
            }
            if (criteria.getContent() != null) {
                specification = specification.and(buildStringSpecification(criteria.getContent(), KnowledgeBase_.content));
            }
            if (criteria.getSummary() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSummary(), KnowledgeBase_.summary));
            }
            if (criteria.getCategory() != null) {
                specification = specification.and(buildSpecification(criteria.getCategory(), KnowledgeBase_.category));
            }
            if (criteria.getSubCategory() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSubCategory(), KnowledgeBase_.subCategory));
            }
            if (criteria.getTags() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTags(), KnowledgeBase_.tags));
            }
            if (criteria.getKeywords() != null) {
                specification = specification.and(buildStringSpecification(criteria.getKeywords(), KnowledgeBase_.keywords));
            }
            if (criteria.getDifficulty() != null) {
                specification = specification.and(buildSpecification(criteria.getDifficulty(), KnowledgeBase_.difficulty));
            }
            if (criteria.getViewCount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getViewCount(), KnowledgeBase_.viewCount));
            }
            if (criteria.getLikeCount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLikeCount(), KnowledgeBase_.likeCount));
            }
            if (criteria.getDislikeCount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getDislikeCount(), KnowledgeBase_.dislikeCount));
            }
            if (criteria.getIsPublic() != null) {
                specification = specification.and(buildSpecification(criteria.getIsPublic(), KnowledgeBase_.isPublic));
            }
            if (criteria.getIsPinned() != null) {
                specification = specification.and(buildSpecification(criteria.getIsPinned(), KnowledgeBase_.isPinned));
            }
            if (criteria.getIsFeatured() != null) {
                specification = specification.and(buildSpecification(criteria.getIsFeatured(), KnowledgeBase_.isFeatured));
            }
            if (criteria.getAttachments() != null) {
                specification = specification.and(buildStringSpecification(criteria.getAttachments(), KnowledgeBase_.attachments));
            }
            if (criteria.getRelatedArticles() != null) {
                specification = specification.and(buildStringSpecification(criteria.getRelatedArticles(), KnowledgeBase_.relatedArticles));
            }
            if (criteria.getReviewStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getReviewStatus(), KnowledgeBase_.reviewStatus));
            }
            if (criteria.getReviewNotes() != null) {
                specification = specification.and(buildStringSpecification(criteria.getReviewNotes(), KnowledgeBase_.reviewNotes));
            }
            if (criteria.getLastReviewDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLastReviewDate(), KnowledgeBase_.lastReviewDate));
            }
            if (criteria.getPublishDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getPublishDate(), KnowledgeBase_.publishDate));
            }
            if (criteria.getExpiryDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getExpiryDate(), KnowledgeBase_.expiryDate));
            }
            if (criteria.getVersion() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getVersion(), KnowledgeBase_.version));
            }
            if (criteria.getLanguage() != null) {
                specification = specification.and(buildStringSpecification(criteria.getLanguage(), KnowledgeBase_.language));
            }
            if (criteria.getGeoRestrictions() != null) {
                specification = specification.and(buildStringSpecification(criteria.getGeoRestrictions(), KnowledgeBase_.geoRestrictions));
            }
            if (criteria.getCreatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedDate(), KnowledgeBase_.createdDate));
            }
            if (criteria.getUpdatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUpdatedDate(), KnowledgeBase_.updatedDate));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), KnowledgeBase_.isActive));
            }
            if (criteria.getCreatedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCreatedById(),
                            root -> root.join(KnowledgeBase_.createdBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getAuthorId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAuthorId(),
                            root -> root.join(KnowledgeBase_.author, JoinType.LEFT).get(UserProfile_.id)
                        )
                    );
            }
            if (criteria.getReviewerId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getReviewerId(),
                            root -> root.join(KnowledgeBase_.reviewer, JoinType.LEFT).get(UserProfile_.id)
                        )
                    );
            }
        }
        return specification;
    }
}
