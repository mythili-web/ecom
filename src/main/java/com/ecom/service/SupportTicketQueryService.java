package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.SupportTicket;
import com.ecom.repository.SupportTicketRepository;
import com.ecom.repository.search.SupportTicketSearchRepository;
import com.ecom.service.criteria.SupportTicketCriteria;
import com.ecom.service.dto.SupportTicketDTO;
import com.ecom.service.mapper.SupportTicketMapper;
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
 * Service for executing complex queries for {@link SupportTicket} entities in the database.
 * The main input is a {@link SupportTicketCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link SupportTicketDTO} or a {@link Page} of {@link SupportTicketDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class SupportTicketQueryService extends QueryService<SupportTicket> {

    private final Logger log = LoggerFactory.getLogger(SupportTicketQueryService.class);

    private final SupportTicketRepository supportTicketRepository;

    private final SupportTicketMapper supportTicketMapper;

    private final SupportTicketSearchRepository supportTicketSearchRepository;

    public SupportTicketQueryService(
        SupportTicketRepository supportTicketRepository,
        SupportTicketMapper supportTicketMapper,
        SupportTicketSearchRepository supportTicketSearchRepository
    ) {
        this.supportTicketRepository = supportTicketRepository;
        this.supportTicketMapper = supportTicketMapper;
        this.supportTicketSearchRepository = supportTicketSearchRepository;
    }

    /**
     * Return a {@link List} of {@link SupportTicketDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<SupportTicketDTO> findByCriteria(SupportTicketCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<SupportTicket> specification = createSpecification(criteria);
        return supportTicketMapper.toDto(supportTicketRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link SupportTicketDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportTicketDTO> findByCriteria(SupportTicketCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<SupportTicket> specification = createSpecification(criteria);
        return supportTicketRepository.findAll(specification, page).map(supportTicketMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(SupportTicketCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<SupportTicket> specification = createSpecification(criteria);
        return supportTicketRepository.count(specification);
    }

    /**
     * Function to convert {@link SupportTicketCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<SupportTicket> createSpecification(SupportTicketCriteria criteria) {
        Specification<SupportTicket> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), SupportTicket_.id));
            }
            if (criteria.getTicketNumber() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTicketNumber(), SupportTicket_.ticketNumber));
            }
            if (criteria.getSubject() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSubject(), SupportTicket_.subject));
            }
            if (criteria.getDescription() != null) {
                specification = specification.and(buildStringSpecification(criteria.getDescription(), SupportTicket_.description));
            }
            if (criteria.getPriority() != null) {
                specification = specification.and(buildSpecification(criteria.getPriority(), SupportTicket_.priority));
            }
            if (criteria.getStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getStatus(), SupportTicket_.status));
            }
            if (criteria.getCategory() != null) {
                specification = specification.and(buildSpecification(criteria.getCategory(), SupportTicket_.category));
            }
            if (criteria.getSubCategory() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSubCategory(), SupportTicket_.subCategory));
            }
            if (criteria.getSource() != null) {
                specification = specification.and(buildSpecification(criteria.getSource(), SupportTicket_.source));
            }
            if (criteria.getEstimatedResolutionTime() != null) {
                specification =
                    specification.and(
                        buildRangeSpecification(criteria.getEstimatedResolutionTime(), SupportTicket_.estimatedResolutionTime)
                    );
            }
            if (criteria.getActualResolutionTime() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getActualResolutionTime(), SupportTicket_.actualResolutionTime));
            }
            if (criteria.getCustomerSatisfactionRating() != null) {
                specification =
                    specification.and(
                        buildRangeSpecification(criteria.getCustomerSatisfactionRating(), SupportTicket_.customerSatisfactionRating)
                    );
            }
            if (criteria.getCustomerFeedback() != null) {
                specification =
                    specification.and(buildStringSpecification(criteria.getCustomerFeedback(), SupportTicket_.customerFeedback));
            }
            if (criteria.getInternalNotes() != null) {
                specification = specification.and(buildStringSpecification(criteria.getInternalNotes(), SupportTicket_.internalNotes));
            }
            if (criteria.getTags() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTags(), SupportTicket_.tags));
            }
            if (criteria.getAttachments() != null) {
                specification = specification.and(buildStringSpecification(criteria.getAttachments(), SupportTicket_.attachments));
            }
            if (criteria.getEscalationLevel() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getEscalationLevel(), SupportTicket_.escalationLevel));
            }
            if (criteria.getIsEscalated() != null) {
                specification = specification.and(buildSpecification(criteria.getIsEscalated(), SupportTicket_.isEscalated));
            }
            if (criteria.getLastActivity() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLastActivity(), SupportTicket_.lastActivity));
            }
            if (criteria.getCreatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedDate(), SupportTicket_.createdDate));
            }
            if (criteria.getUpdatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUpdatedDate(), SupportTicket_.updatedDate));
            }
            if (criteria.getResolvedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getResolvedDate(), SupportTicket_.resolvedDate));
            }
            if (criteria.getClosedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getClosedDate(), SupportTicket_.closedDate));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), SupportTicket_.isActive));
            }
            if (criteria.getGeoLocationId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getGeoLocationId(), SupportTicket_.geoLocationId));
            }
            if (criteria.getMessagesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getMessagesId(),
                            root -> root.join(SupportTicket_.messages, JoinType.LEFT).get(TicketMessage_.id)
                        )
                    );
            }
            if (criteria.getEscalationsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getEscalationsId(),
                            root -> root.join(SupportTicket_.escalations, JoinType.LEFT).get(TicketEscalation_.id)
                        )
                    );
            }
            if (criteria.getCreatedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCreatedById(),
                            root -> root.join(SupportTicket_.createdBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getAssignedAgentId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAssignedAgentId(),
                            root -> root.join(SupportTicket_.assignedAgent, JoinType.LEFT).get(SupportAgent_.id)
                        )
                    );
            }
            if (criteria.getAssignedTeamId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAssignedTeamId(),
                            root -> root.join(SupportTicket_.assignedTeam, JoinType.LEFT).get(SupportTeam_.id)
                        )
                    );
            }
            if (criteria.getCustomerId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCustomerId(),
                            root -> root.join(SupportTicket_.customer, JoinType.LEFT).get(UserProfile_.id)
                        )
                    );
            }
            if (criteria.getProductId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getProductId(),
                            root -> root.join(SupportTicket_.product, JoinType.LEFT).get(Product_.id)
                        )
                    );
            }
            if (criteria.getOrderId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getOrderId(), root -> root.join(SupportTicket_.order, JoinType.LEFT).get(Order_.id))
                    );
            }
        }
        return specification;
    }
}
