package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.SupportAgent;
import com.ecom.repository.SupportAgentRepository;
import com.ecom.repository.search.SupportAgentSearchRepository;
import com.ecom.service.criteria.SupportAgentCriteria;
import com.ecom.service.dto.SupportAgentDTO;
import com.ecom.service.mapper.SupportAgentMapper;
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
 * Service for executing complex queries for {@link SupportAgent} entities in the database.
 * The main input is a {@link SupportAgentCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link SupportAgentDTO} or a {@link Page} of {@link SupportAgentDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class SupportAgentQueryService extends QueryService<SupportAgent> {

    private final Logger log = LoggerFactory.getLogger(SupportAgentQueryService.class);

    private final SupportAgentRepository supportAgentRepository;

    private final SupportAgentMapper supportAgentMapper;

    private final SupportAgentSearchRepository supportAgentSearchRepository;

    public SupportAgentQueryService(
        SupportAgentRepository supportAgentRepository,
        SupportAgentMapper supportAgentMapper,
        SupportAgentSearchRepository supportAgentSearchRepository
    ) {
        this.supportAgentRepository = supportAgentRepository;
        this.supportAgentMapper = supportAgentMapper;
        this.supportAgentSearchRepository = supportAgentSearchRepository;
    }

    /**
     * Return a {@link List} of {@link SupportAgentDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<SupportAgentDTO> findByCriteria(SupportAgentCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<SupportAgent> specification = createSpecification(criteria);
        return supportAgentMapper.toDto(supportAgentRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link SupportAgentDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<SupportAgentDTO> findByCriteria(SupportAgentCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<SupportAgent> specification = createSpecification(criteria);
        return supportAgentRepository.findAll(specification, page).map(supportAgentMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(SupportAgentCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<SupportAgent> specification = createSpecification(criteria);
        return supportAgentRepository.count(specification);
    }

    /**
     * Function to convert {@link SupportAgentCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<SupportAgent> createSpecification(SupportAgentCriteria criteria) {
        Specification<SupportAgent> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), SupportAgent_.id));
            }
            if (criteria.getFirstName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getFirstName(), SupportAgent_.firstName));
            }
            if (criteria.getLastName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getLastName(), SupportAgent_.lastName));
            }
            if (criteria.getEmail() != null) {
                specification = specification.and(buildStringSpecification(criteria.getEmail(), SupportAgent_.email));
            }
            if (criteria.getPhone() != null) {
                specification = specification.and(buildStringSpecification(criteria.getPhone(), SupportAgent_.phone));
            }
            if (criteria.getSkills() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSkills(), SupportAgent_.skills));
            }
            if (criteria.getLanguages() != null) {
                specification = specification.and(buildStringSpecification(criteria.getLanguages(), SupportAgent_.languages));
            }
            if (criteria.getSpecializations() != null) {
                specification = specification.and(buildStringSpecification(criteria.getSpecializations(), SupportAgent_.specializations));
            }
            if (criteria.getMaxConcurrentTickets() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getMaxConcurrentTickets(), SupportAgent_.maxConcurrentTickets));
            }
            if (criteria.getCurrentTicketCount() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getCurrentTicketCount(), SupportAgent_.currentTicketCount));
            }
            if (criteria.getStatus() != null) {
                specification = specification.and(buildSpecification(criteria.getStatus(), SupportAgent_.status));
            }
            if (criteria.getShift() != null) {
                specification = specification.and(buildSpecification(criteria.getShift(), SupportAgent_.shift));
            }
            if (criteria.getTimezone() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTimezone(), SupportAgent_.timezone));
            }
            if (criteria.getAverageResolutionTime() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getAverageResolutionTime(), SupportAgent_.averageResolutionTime));
            }
            if (criteria.getCustomerSatisfactionRating() != null) {
                specification =
                    specification.and(
                        buildRangeSpecification(criteria.getCustomerSatisfactionRating(), SupportAgent_.customerSatisfactionRating)
                    );
            }
            if (criteria.getTotalTicketsResolved() != null) {
                specification =
                    specification.and(buildRangeSpecification(criteria.getTotalTicketsResolved(), SupportAgent_.totalTicketsResolved));
            }
            if (criteria.getEscalationRate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getEscalationRate(), SupportAgent_.escalationRate));
            }
            if (criteria.getHireDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getHireDate(), SupportAgent_.hireDate));
            }
            if (criteria.getLastLoginDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLastLoginDate(), SupportAgent_.lastLoginDate));
            }
            if (criteria.getIsOnline() != null) {
                specification = specification.and(buildSpecification(criteria.getIsOnline(), SupportAgent_.isOnline));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), SupportAgent_.isActive));
            }
            if (criteria.getCreatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCreatedDate(), SupportAgent_.createdDate));
            }
            if (criteria.getUpdatedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getUpdatedDate(), SupportAgent_.updatedDate));
            }
            if (criteria.getGeoLocationIds() != null) {
                specification = specification.and(buildStringSpecification(criteria.getGeoLocationIds(), SupportAgent_.geoLocationIds));
            }
            if (criteria.getUserId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getUserId(), root -> root.join(SupportAgent_.user, JoinType.LEFT).get(User_.id))
                    );
            }
            if (criteria.getAssignedTicketsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAssignedTicketsId(),
                            root -> root.join(SupportAgent_.assignedTickets, JoinType.LEFT).get(SupportTicket_.id)
                        )
                    );
            }
            if (criteria.getAgentMetricsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAgentMetricsId(),
                            root -> root.join(SupportAgent_.agentMetrics, JoinType.LEFT).get(SupportMetrics_.id)
                        )
                    );
            }
            if (criteria.getChatSessionsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getChatSessionsId(),
                            root -> root.join(SupportAgent_.chatSessions, JoinType.LEFT).get(ChatSession_.id)
                        )
                    );
            }
            if (criteria.getCreatedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getCreatedById(),
                            root -> root.join(SupportAgent_.createdBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getModifiedById() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getModifiedById(),
                            root -> root.join(SupportAgent_.modifiedBy, JoinType.LEFT).get(User_.id)
                        )
                    );
            }
            if (criteria.getTeamId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getTeamId(), root -> root.join(SupportAgent_.team, JoinType.LEFT).get(SupportTeam_.id))
                    );
            }
            if (criteria.getTeamId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getTeamId(), root -> root.join(SupportAgent_.team, JoinType.LEFT).get(SupportTeam_.id))
                    );
            }
        }
        return specification;
    }
}
