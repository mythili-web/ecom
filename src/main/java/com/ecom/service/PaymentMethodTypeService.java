package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.PaymentMethodType;
import com.ecom.repository.PaymentMethodTypeRepository;
import com.ecom.repository.search.PaymentMethodTypeSearchRepository;
import com.ecom.service.dto.PaymentMethodTypeDTO;
import com.ecom.service.dto.PaymentMethodTypeSimpleDTO;
import com.ecom.service.mapper.PaymentMethodTypeMapper;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link PaymentMethodType}.
 */
@Service
@Transactional
public class PaymentMethodTypeService {

    private final Logger log = LoggerFactory.getLogger(PaymentMethodTypeService.class);

    private final PaymentMethodTypeRepository paymentMethodTypeRepository;

    private final PaymentMethodTypeMapper paymentMethodTypeMapper;

    private final PaymentMethodTypeSearchRepository paymentMethodTypeSearchRepository;

    public PaymentMethodTypeService(
        PaymentMethodTypeRepository paymentMethodTypeRepository,
        PaymentMethodTypeMapper paymentMethodTypeMapper,
        PaymentMethodTypeSearchRepository paymentMethodTypeSearchRepository
    ) {
        this.paymentMethodTypeRepository = paymentMethodTypeRepository;
        this.paymentMethodTypeMapper = paymentMethodTypeMapper;
        this.paymentMethodTypeSearchRepository = paymentMethodTypeSearchRepository;
    }

    /**
     * Save a paymentMethodType.
     *
     * @param paymentMethodTypeDTO the entity to save.
     * @return the persisted entity.
     */
    public PaymentMethodTypeDTO save(PaymentMethodTypeDTO paymentMethodTypeDTO) {
        log.debug("Request to save PaymentMethodType : {}", paymentMethodTypeDTO);
        PaymentMethodType paymentMethodType = paymentMethodTypeMapper.toEntity(paymentMethodTypeDTO);
        paymentMethodType = paymentMethodTypeRepository.save(paymentMethodType);
        PaymentMethodTypeDTO result = paymentMethodTypeMapper.toDto(paymentMethodType);
        paymentMethodTypeSearchRepository.index(paymentMethodType);
        return result;
    }

    /**
     * Update a paymentMethodType.
     *
     * @param paymentMethodTypeDTO the entity to save.
     * @return the persisted entity.
     */
    public PaymentMethodTypeDTO update(PaymentMethodTypeDTO paymentMethodTypeDTO) {
        log.debug("Request to update PaymentMethodType : {}", paymentMethodTypeDTO);
        PaymentMethodType paymentMethodType = paymentMethodTypeMapper.toEntity(paymentMethodTypeDTO);
        paymentMethodType = paymentMethodTypeRepository.save(paymentMethodType);
        PaymentMethodTypeDTO result = paymentMethodTypeMapper.toDto(paymentMethodType);
        paymentMethodTypeSearchRepository.index(paymentMethodType);
        return result;
    }

    /**
     * Partially update a paymentMethodType.
     *
     * @param paymentMethodTypeDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PaymentMethodTypeDTO> partialUpdate(PaymentMethodTypeDTO paymentMethodTypeDTO) {
        log.debug("Request to partially update PaymentMethodType : {}", paymentMethodTypeDTO);

        return paymentMethodTypeRepository
            .findById(paymentMethodTypeDTO.getId())
            .map(existingPaymentMethodType -> {
                paymentMethodTypeMapper.partialUpdate(existingPaymentMethodType, paymentMethodTypeDTO);

                return existingPaymentMethodType;
            })
            .map(paymentMethodTypeRepository::save)
            .map(savedPaymentMethodType -> {
                paymentMethodTypeSearchRepository.save(savedPaymentMethodType);

                return savedPaymentMethodType;
            })
            .map(paymentMethodTypeMapper::toDto);
    }

    /**
     * Get all the paymentMethodTypes.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PaymentMethodTypeDTO> findAll(Pageable pageable) {
        log.debug("Request to get all PaymentMethodTypes");
        return paymentMethodTypeRepository.findAll(pageable).map(paymentMethodTypeMapper::toDto);
    }

    /**
     * Get one paymentMethodType by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PaymentMethodTypeDTO> findOne(Long id) {
        log.debug("Request to get PaymentMethodType : {}", id);
        return paymentMethodTypeRepository.findById(id).map(paymentMethodTypeMapper::toDto);
    }

    /**
     * Delete the paymentMethodType by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete PaymentMethodType : {}", id);
        paymentMethodTypeRepository.deleteById(id);
        paymentMethodTypeSearchRepository.deleteById(id);
    }

    /**
     * Search for the paymentMethodType corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<PaymentMethodTypeDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of PaymentMethodTypes for query {}", query);
        return paymentMethodTypeSearchRepository.search(query, pageable).map(paymentMethodTypeMapper::toDto);
    }

    /**
     * Get active payment method types available for a given country.
     *
     * @param countryId the country id to filter by.
     * @return list of active PaymentMethodTypeDTO
     */
    @Transactional(readOnly = true)
    public List<PaymentMethodTypeDTO> findActiveByCountryId(Long countryId) {
        log.debug("Request to get active PaymentMethodTypes for country : {}", countryId);
        List<PaymentMethodType> methods = paymentMethodTypeRepository.findActiveByCountryId(countryId);
        return paymentMethodTypeMapper.toDto(methods);
    }

    /**
     * Get active payment method types available for a given country (simplified response).
     *
     * @param countryId the country id to filter by.
     * @return list of active PaymentMethodTypeSimpleDTO with id, name, logoUrl, and iconUrl
     */
    @Transactional(readOnly = true)
    public List<PaymentMethodTypeSimpleDTO> findActiveByCountryIdSimple(Long countryId) {
        log.debug("Request to get active PaymentMethodTypes (simple) for country : {}", countryId);
        List<PaymentMethodType> methods = paymentMethodTypeRepository.findActiveByCountryId(countryId);
        return methods
            .stream()
            .map(method -> new PaymentMethodTypeSimpleDTO(method.getId(), method.getName(), method.getLogoUrl(), method.getIconUrl()))
            .collect(java.util.stream.Collectors.toList());
    }
}
