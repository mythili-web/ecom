package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ContactForm;
import com.ecom.repository.ContactFormRepository;
import com.ecom.repository.search.ContactFormSearchRepository;
import com.ecom.service.dto.ContactFormDTO;
import com.ecom.service.mapper.ContactFormMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ContactForm}.
 */
@Service
@Transactional
public class ContactFormService {

    private final Logger log = LoggerFactory.getLogger(ContactFormService.class);

    private final ContactFormRepository contactFormRepository;

    private final ContactFormMapper contactFormMapper;

    private final ContactFormSearchRepository contactFormSearchRepository;

    public ContactFormService(
        ContactFormRepository contactFormRepository,
        ContactFormMapper contactFormMapper,
        ContactFormSearchRepository contactFormSearchRepository
    ) {
        this.contactFormRepository = contactFormRepository;
        this.contactFormMapper = contactFormMapper;
        this.contactFormSearchRepository = contactFormSearchRepository;
    }

    /**
     * Save a contactForm.
     *
     * @param contactFormDTO the entity to save.
     * @return the persisted entity.
     */
    public ContactFormDTO save(ContactFormDTO contactFormDTO) {
        log.debug("Request to save ContactForm : {}", contactFormDTO);
        ContactForm contactForm = contactFormMapper.toEntity(contactFormDTO);
        contactForm = contactFormRepository.save(contactForm);
        ContactFormDTO result = contactFormMapper.toDto(contactForm);
        contactFormSearchRepository.index(contactForm);
        return result;
    }

    /**
     * Update a contactForm.
     *
     * @param contactFormDTO the entity to save.
     * @return the persisted entity.
     */
    public ContactFormDTO update(ContactFormDTO contactFormDTO) {
        log.debug("Request to update ContactForm : {}", contactFormDTO);
        ContactForm contactForm = contactFormMapper.toEntity(contactFormDTO);
        contactForm = contactFormRepository.save(contactForm);
        ContactFormDTO result = contactFormMapper.toDto(contactForm);
        contactFormSearchRepository.index(contactForm);
        return result;
    }

    /**
     * Partially update a contactForm.
     *
     * @param contactFormDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ContactFormDTO> partialUpdate(ContactFormDTO contactFormDTO) {
        log.debug("Request to partially update ContactForm : {}", contactFormDTO);

        return contactFormRepository
            .findById(contactFormDTO.getId())
            .map(existingContactForm -> {
                contactFormMapper.partialUpdate(existingContactForm, contactFormDTO);

                return existingContactForm;
            })
            .map(contactFormRepository::save)
            .map(savedContactForm -> {
                contactFormSearchRepository.save(savedContactForm);

                return savedContactForm;
            })
            .map(contactFormMapper::toDto);
    }

    /**
     * Get all the contactForms.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ContactFormDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ContactForms");
        return contactFormRepository.findAll(pageable).map(contactFormMapper::toDto);
    }

    /**
     * Get one contactForm by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ContactFormDTO> findOne(Long id) {
        log.debug("Request to get ContactForm : {}", id);
        return contactFormRepository.findById(id).map(contactFormMapper::toDto);
    }

    /**
     * Delete the contactForm by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ContactForm : {}", id);
        contactFormRepository.deleteById(id);
        contactFormSearchRepository.deleteById(id);
    }

    /**
     * Search for the contactForm corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ContactFormDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ContactForms for query {}", query);
        return contactFormSearchRepository.search(query, pageable).map(contactFormMapper::toDto);
    }
}
