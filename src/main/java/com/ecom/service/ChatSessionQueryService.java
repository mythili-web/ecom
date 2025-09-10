package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.ChatSession;
import com.ecom.repository.ChatSessionRepository;
import com.ecom.repository.search.ChatSessionSearchRepository;
import com.ecom.service.criteria.ChatSessionCriteria;
import com.ecom.service.dto.ChatSessionDTO;
import com.ecom.service.mapper.ChatSessionMapper;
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
 * Service for executing complex queries for {@link ChatSession} entities in the database.
 * The main input is a {@link ChatSessionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link ChatSessionDTO} or a {@link Page} of {@link ChatSessionDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ChatSessionQueryService extends QueryService<ChatSession> {

    private final Logger log = LoggerFactory.getLogger(ChatSessionQueryService.class);

    private final ChatSessionRepository chatSessionRepository;

    private final ChatSessionMapper chatSessionMapper;

    private final ChatSessionSearchRepository chatSessionSearchRepository;

    public ChatSessionQueryService(
        ChatSessionRepository chatSessionRepository,
        ChatSessionMapper chatSessionMapper,
        ChatSessionSearchRepository chatSessionSearchRepository
    ) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatSessionMapper = chatSessionMapper;
        this.chatSessionSearchRepository = chatSessionSearchRepository;
    }

    /**
     * Return a {@link List} of {@link ChatSessionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<ChatSessionDTO> findByCriteria(ChatSessionCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<ChatSession> specification = createSpecification(criteria);
        return chatSessionMapper.toDto(chatSessionRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link ChatSessionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ChatSessionDTO> findByCriteria(ChatSessionCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<ChatSession> specification = createSpecification(criteria);
        return chatSessionRepository.findAll(specification, page).map(chatSessionMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ChatSessionCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<ChatSession> specification = createSpecification(criteria);
        return chatSessionRepository.count(specification);
    }

    /**
     * Function to convert {@link ChatSessionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<ChatSession> createSpecification(ChatSessionCriteria criteria) {
        Specification<ChatSession> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), ChatSession_.id));
            }
            if (criteria.getSessionId() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSessionId(), ChatSession_.sessionId));
            }
            if (criteria.getSessionStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getSessionStatus(), ChatSession_.sessionStatus));
            }
            if (criteria.getStartTime() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getStartTime(), ChatSession_.startTime));
            }
            if (criteria.getEndTime() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getEndTime(), ChatSession_.endTime));
            }
            if (criteria.getWaitTime() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getWaitTime(), ChatSession_.waitTime));
            }
            if (criteria.getResponseTime() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getResponseTime(), ChatSession_.responseTime));
            }
            if (criteria.getCustomerSatisfactionRating() != null) {
                specification =
                    specification.and(
                        buildRangeSpecification(criteria.getCustomerSatisfactionRating(), ChatSession_.customerSatisfactionRating)
                    );
            }
            if (criteria.getChatTranscript() != null) {
                specification = specification.and(buildStringSpecification(criteria.getChatTranscript(), ChatSession_.chatTranscript));
            }
            if (criteria.getTags() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTags(), ChatSession_.tags));
            }
            if (criteria.getTransferCount() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getTransferCount(), ChatSession_.transferCount));
            }
            if (criteria.getTransferReason() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTransferReason(), ChatSession_.transferReason));
            }
            if (criteria.getIsProactive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsProactive(), ChatSession_.isProactive));
            }
            if (criteria.getSource() != null) {
                specification = specification.and(buildSpecification(criteria.getSource(), ChatSession_.source));
            }
            if (criteria.getIpAddress() != null) {
                specification = specification.and(buildStringSpecification(criteria.getIpAddress(), ChatSession_.ipAddress));
            }
            if (criteria.getUserAgent() != null) {
                specification = specification.and(buildStringSpecification(criteria.getUserAgent(), ChatSession_.userAgent));
            }
            if (criteria.getReferrerUrl() != null) {
                specification = specification.and(buildStringSpecification(criteria.getReferrerUrl(), ChatSession_.referrerUrl));
            }
            if (criteria.getGeoLocationId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getGeoLocationId(), ChatSession_.geoLocationId));
            }
            if (criteria.getLanguage() != null) {
                specification = specification.and(buildStringSpecification(criteria.getLanguage(), ChatSession_.language));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), ChatSession_.isActive));
            }
            if (criteria.getCreatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedDate(), ChatSession_.createdDate));
            }
            if (criteria.getUpdatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUpdatedDate(), ChatSession_.updatedDate));
            }
            if (criteria.getMessagesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getMessagesId(),
                            root -> root.join(ChatSession_.messages, JoinType.LEFT).get(ChatMessage_.id)
                        )
                    );
            }
            if (criteria.getCreatedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCreatedById(),
                            root -> root.join(ChatSession_.createdBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getModifiedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getModifiedById(),
                            root -> root.join(ChatSession_.modifiedBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getCustomerId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCustomerId(),
                            root -> root.join(ChatSession_.customer, JoinType.LEFT).get(UserProfile_.id)
                        )
                    );
            }
            if (criteria.getAgentId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAgentId(),
                            root -> root.join(ChatSession_.agent, JoinType.LEFT).get(SupportAgent_.id)
                        )
                    );
            }
        }
        return specification;
    }
}
