package com.ecom.service;

import com.ecom.domain.*; // for static metamodels
import com.ecom.domain.Vendor;
import com.ecom.repository.VendorRepository;
import com.ecom.repository.search.VendorSearchRepository;
import com.ecom.service.criteria.VendorCriteria;
import com.ecom.service.dto.VendorDTO;
import com.ecom.service.mapper.VendorMapper;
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
 * Service for executing complex queries for {@link Vendor} entities in the database.
 * The main input is a {@link VendorCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link VendorDTO} or a {@link Page} of {@link VendorDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class VendorQueryService extends QueryService<Vendor> {

    private final Logger log = LoggerFactory.getLogger(VendorQueryService.class);

    private final VendorRepository vendorRepository;

    private final VendorMapper vendorMapper;

    private final VendorSearchRepository vendorSearchRepository;

    public VendorQueryService(VendorRepository vendorRepository, VendorMapper vendorMapper, VendorSearchRepository vendorSearchRepository) {
        this.vendorRepository = vendorRepository;
        this.vendorMapper = vendorMapper;
        this.vendorSearchRepository = vendorSearchRepository;
    }

    /**
     * Return a {@link List} of {@link VendorDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<VendorDTO> findByCriteria(VendorCriteria criteria) {
        log.debug("find by criteria : {}", criteria);
        final Specification<Vendor> specification = createSpecification(criteria);
        return vendorMapper.toDto(vendorRepository.findAll(specification));
    }

    /**
     * Return a {@link Page} of {@link VendorDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<VendorDTO> findByCriteria(VendorCriteria criteria, Pageable page) {
        log.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Vendor> specification = createSpecification(criteria);
        return vendorRepository.findAll(specification, page).map(vendorMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(VendorCriteria criteria) {
        log.debug("count by criteria : {}", criteria);
        final Specification<Vendor> specification = createSpecification(criteria);
        return vendorRepository.count(specification);
    }

    /**
     * Function to convert {@link VendorCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Vendor> createSpecification(VendorCriteria criteria) {
        Specification<Vendor> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            if (criteria.getDistinct() != null) {
                specification = specification.and(distinct(criteria.getDistinct()));
            }
            if (criteria.getId() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getId(), Vendor_.id));
            }
            if (criteria.getName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getName(), Vendor_.name));
            }
            if (criteria.getCompanyName() != null) {
                specification = specification.and(buildStringSpecification(criteria.getCompanyName(), Vendor_.companyName));
            }
            if (criteria.getEmail() != null) {
                specification = specification.and(buildStringSpecification(criteria.getEmail(), Vendor_.email));
            }
            if (criteria.getPhone() != null) {
                specification = specification.and(buildStringSpecification(criteria.getPhone(), Vendor_.phone));
            }
            if (criteria.getWebsite() != null) {
                specification = specification.and(buildStringSpecification(criteria.getWebsite(), Vendor_.website));
            }
            if (criteria.getLogo() != null) {
                specification = specification.and(buildStringSpecification(criteria.getLogo(), Vendor_.logo));
            }
            if (criteria.getRating() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getRating(), Vendor_.rating));
            }
            if (criteria.getIsActive() != null) {
                specification = specification.and(buildSpecification(criteria.getIsActive(), Vendor_.isActive));
            }
            if (criteria.getIsVerified() != null) {
                specification = specification.and(buildSpecification(criteria.getIsVerified(), Vendor_.isVerified));
            }
            if (criteria.getVerificationDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getVerificationDate(), Vendor_.verificationDate));
            }
            if (criteria.getCommissionRate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getCommissionRate(), Vendor_.commissionRate));
            }
            if (criteria.getBusinessType() != null) {
                specification = specification.and(buildSpecification(criteria.getBusinessType(), Vendor_.businessType));
            }
            if (criteria.getTaxNumber() != null) {
                specification = specification.and(buildStringSpecification(criteria.getTaxNumber(), Vendor_.taxNumber));
            }
            if (criteria.getBusinessLicense() != null) {
                specification = specification.and(buildStringSpecification(criteria.getBusinessLicense(), Vendor_.businessLicense));
            }
            if (criteria.getBankAccountDetails() != null) {
                specification = specification.and(buildStringSpecification(criteria.getBankAccountDetails(), Vendor_.bankAccountDetails));
            }
            if (criteria.getJoinedDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getJoinedDate(), Vendor_.joinedDate));
            }
            if (criteria.getLastActiveDate() != null) {
                specification = specification.and(buildRangeSpecification(criteria.getLastActiveDate(), Vendor_.lastActiveDate));
            }
            if (criteria.getProductsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(criteria.getProductsId(), root -> root.join(Vendor_.products, JoinType.LEFT).get(Product_.id))
                    );
            }
            if (criteria.getAddressesId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getAddressesId(),
                            root -> root.join(Vendor_.addresses, JoinType.LEFT).get(VendorAddress_.id)
                        )
                    );
            }
            if (criteria.getNotificationsId() != null) {
                specification =
                    specification.and(
                        buildSpecification(
                            criteria.getNotificationsId(),
                            root -> root.join(Vendor_.notifications, JoinType.LEFT).get(Notification_.id)
                        )
                    );
            }
        }
        return specification;
    }
}
