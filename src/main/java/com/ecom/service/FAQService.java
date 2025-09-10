package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.FAQ;
import com.ecom.repository.FAQRepository;
import com.ecom.repository.search.FAQSearchRepository;
import com.ecom.service.dto.FAQDTO;
import com.ecom.service.mapper.FAQMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link FAQ}.
 */
@Service
@Transactional
public class FAQService {

    private final Logger log = LoggerFactory.getLogger(FAQService.class);

    private final FAQRepository fAQRepository;

    private final FAQMapper fAQMapper;

    private final FAQSearchRepository fAQSearchRepository;

    public FAQService(FAQRepository fAQRepository, FAQMapper fAQMapper, FAQSearchRepository fAQSearchRepository) {
        this.fAQRepository = fAQRepository;
        this.fAQMapper = fAQMapper;
        this.fAQSearchRepository = fAQSearchRepository;
    }

    /**
     * Save a fAQ.
     *
     * @param fAQDTO the entity to save.
     * @return the persisted entity.
     */
    public FAQDTO save(FAQDTO fAQDTO) {
        log.debug("Request to save FAQ : {}", fAQDTO);
        FAQ fAQ = fAQMapper.toEntity(fAQDTO);
        fAQ = fAQRepository.save(fAQ);
        FAQDTO result = fAQMapper.toDto(fAQ);
        fAQSearchRepository.index(fAQ);
        return result;
    }

    /**
     * Update a fAQ.
     *
     * @param fAQDTO the entity to save.
     * @return the persisted entity.
     */
    public FAQDTO update(FAQDTO fAQDTO) {
        log.debug("Request to update FAQ : {}", fAQDTO);
        FAQ fAQ = fAQMapper.toEntity(fAQDTO);
        fAQ = fAQRepository.save(fAQ);
        FAQDTO result = fAQMapper.toDto(fAQ);
        fAQSearchRepository.index(fAQ);
        return result;
    }

    /**
     * Partially update a fAQ.
     *
     * @param fAQDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<FAQDTO> partialUpdate(FAQDTO fAQDTO) {
        log.debug("Request to partially update FAQ : {}", fAQDTO);

        return fAQRepository
            .findById(fAQDTO.getId())
            .map(existingFAQ -> {
                fAQMapper.partialUpdate(existingFAQ, fAQDTO);

                return existingFAQ;
            })
            .map(fAQRepository::save)
            .map(savedFAQ -> {
                fAQSearchRepository.save(savedFAQ);

                return savedFAQ;
            })
            .map(fAQMapper::toDto);
    }

    /**
     * Get all the fAQS.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<FAQDTO> findAll(Pageable pageable) {
        log.debug("Request to get all FAQS");
        return fAQRepository.findAll(pageable).map(fAQMapper::toDto);
    }

    /**
     * Get one fAQ by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<FAQDTO> findOne(Long id) {
        log.debug("Request to get FAQ : {}", id);
        return fAQRepository.findById(id).map(fAQMapper::toDto);
    }

    /**
     * Delete the fAQ by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete FAQ : {}", id);
        fAQRepository.deleteById(id);
        fAQSearchRepository.deleteById(id);
    }

    /**
     * Search for the fAQ corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<FAQDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of FAQS for query {}", query);
        return fAQSearchRepository.search(query, pageable).map(fAQMapper::toDto);
    }
}
