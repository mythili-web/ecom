package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ResponseTemplate;
import com.ecom.repository.ResponseTemplateRepository;
import com.ecom.repository.search.ResponseTemplateSearchRepository;
import com.ecom.service.dto.ResponseTemplateDTO;
import com.ecom.service.mapper.ResponseTemplateMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ResponseTemplate}.
 */
@Service
@Transactional
public class ResponseTemplateService {

    private final Logger log = LoggerFactory.getLogger(ResponseTemplateService.class);

    private final ResponseTemplateRepository responseTemplateRepository;

    private final ResponseTemplateMapper responseTemplateMapper;

    private final ResponseTemplateSearchRepository responseTemplateSearchRepository;

    public ResponseTemplateService(
        ResponseTemplateRepository responseTemplateRepository,
        ResponseTemplateMapper responseTemplateMapper,
        ResponseTemplateSearchRepository responseTemplateSearchRepository
    ) {
        this.responseTemplateRepository = responseTemplateRepository;
        this.responseTemplateMapper = responseTemplateMapper;
        this.responseTemplateSearchRepository = responseTemplateSearchRepository;
    }

    /**
     * Save a responseTemplate.
     *
     * @param responseTemplateDTO the entity to save.
     * @return the persisted entity.
     */
    public ResponseTemplateDTO save(ResponseTemplateDTO responseTemplateDTO) {
        log.debug("Request to save ResponseTemplate : {}", responseTemplateDTO);
        ResponseTemplate responseTemplate = responseTemplateMapper.toEntity(responseTemplateDTO);
        responseTemplate = responseTemplateRepository.save(responseTemplate);
        ResponseTemplateDTO result = responseTemplateMapper.toDto(responseTemplate);
        responseTemplateSearchRepository.index(responseTemplate);
        return result;
    }

    /**
     * Update a responseTemplate.
     *
     * @param responseTemplateDTO the entity to save.
     * @return the persisted entity.
     */
    public ResponseTemplateDTO update(ResponseTemplateDTO responseTemplateDTO) {
        log.debug("Request to update ResponseTemplate : {}", responseTemplateDTO);
        ResponseTemplate responseTemplate = responseTemplateMapper.toEntity(responseTemplateDTO);
        responseTemplate = responseTemplateRepository.save(responseTemplate);
        ResponseTemplateDTO result = responseTemplateMapper.toDto(responseTemplate);
        responseTemplateSearchRepository.index(responseTemplate);
        return result;
    }

    /**
     * Partially update a responseTemplate.
     *
     * @param responseTemplateDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ResponseTemplateDTO> partialUpdate(ResponseTemplateDTO responseTemplateDTO) {
        log.debug("Request to partially update ResponseTemplate : {}", responseTemplateDTO);

        return responseTemplateRepository
            .findById(responseTemplateDTO.getId())
            .map(existingResponseTemplate -> {
                responseTemplateMapper.partialUpdate(existingResponseTemplate, responseTemplateDTO);

                return existingResponseTemplate;
            })
            .map(responseTemplateRepository::save)
            .map(savedResponseTemplate -> {
                responseTemplateSearchRepository.save(savedResponseTemplate);

                return savedResponseTemplate;
            })
            .map(responseTemplateMapper::toDto);
    }

    /**
     * Get all the responseTemplates.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ResponseTemplateDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ResponseTemplates");
        return responseTemplateRepository.findAll(pageable).map(responseTemplateMapper::toDto);
    }

    /**
     * Get one responseTemplate by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ResponseTemplateDTO> findOne(Long id) {
        log.debug("Request to get ResponseTemplate : {}", id);
        return responseTemplateRepository.findById(id).map(responseTemplateMapper::toDto);
    }

    /**
     * Delete the responseTemplate by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ResponseTemplate : {}", id);
        responseTemplateRepository.deleteById(id);
        responseTemplateSearchRepository.deleteById(id);
    }

    /**
     * Search for the responseTemplate corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ResponseTemplateDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ResponseTemplates for query {}", query);
        return responseTemplateSearchRepository.search(query, pageable).map(responseTemplateMapper::toDto);
    }
}
