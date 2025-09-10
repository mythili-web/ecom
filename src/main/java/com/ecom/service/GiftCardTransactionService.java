package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.GiftCardTransaction;
import com.ecom.repository.GiftCardTransactionRepository;
import com.ecom.repository.search.GiftCardTransactionSearchRepository;
import com.ecom.service.dto.GiftCardTransactionDTO;
import com.ecom.service.mapper.GiftCardTransactionMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link GiftCardTransaction}.
 */
@Service
@Transactional
public class GiftCardTransactionService {

    private final Logger log = LoggerFactory.getLogger(GiftCardTransactionService.class);

    private final GiftCardTransactionRepository giftCardTransactionRepository;

    private final GiftCardTransactionMapper giftCardTransactionMapper;

    private final GiftCardTransactionSearchRepository giftCardTransactionSearchRepository;

    public GiftCardTransactionService(
        GiftCardTransactionRepository giftCardTransactionRepository,
        GiftCardTransactionMapper giftCardTransactionMapper,
        GiftCardTransactionSearchRepository giftCardTransactionSearchRepository
    ) {
        this.giftCardTransactionRepository = giftCardTransactionRepository;
        this.giftCardTransactionMapper = giftCardTransactionMapper;
        this.giftCardTransactionSearchRepository = giftCardTransactionSearchRepository;
    }

    /**
     * Save a giftCardTransaction.
     *
     * @param giftCardTransactionDTO the entity to save.
     * @return the persisted entity.
     */
    public GiftCardTransactionDTO save(GiftCardTransactionDTO giftCardTransactionDTO) {
        log.debug("Request to save GiftCardTransaction : {}", giftCardTransactionDTO);
        GiftCardTransaction giftCardTransaction = giftCardTransactionMapper.toEntity(giftCardTransactionDTO);
        giftCardTransaction = giftCardTransactionRepository.save(giftCardTransaction);
        GiftCardTransactionDTO result = giftCardTransactionMapper.toDto(giftCardTransaction);
        giftCardTransactionSearchRepository.index(giftCardTransaction);
        return result;
    }

    /**
     * Update a giftCardTransaction.
     *
     * @param giftCardTransactionDTO the entity to save.
     * @return the persisted entity.
     */
    public GiftCardTransactionDTO update(GiftCardTransactionDTO giftCardTransactionDTO) {
        log.debug("Request to update GiftCardTransaction : {}", giftCardTransactionDTO);
        GiftCardTransaction giftCardTransaction = giftCardTransactionMapper.toEntity(giftCardTransactionDTO);
        giftCardTransaction = giftCardTransactionRepository.save(giftCardTransaction);
        GiftCardTransactionDTO result = giftCardTransactionMapper.toDto(giftCardTransaction);
        giftCardTransactionSearchRepository.index(giftCardTransaction);
        return result;
    }

    /**
     * Partially update a giftCardTransaction.
     *
     * @param giftCardTransactionDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<GiftCardTransactionDTO> partialUpdate(GiftCardTransactionDTO giftCardTransactionDTO) {
        log.debug("Request to partially update GiftCardTransaction : {}", giftCardTransactionDTO);

        return giftCardTransactionRepository
            .findById(giftCardTransactionDTO.getId())
            .map(existingGiftCardTransaction -> {
                giftCardTransactionMapper.partialUpdate(existingGiftCardTransaction, giftCardTransactionDTO);

                return existingGiftCardTransaction;
            })
            .map(giftCardTransactionRepository::save)
            .map(savedGiftCardTransaction -> {
                giftCardTransactionSearchRepository.save(savedGiftCardTransaction);

                return savedGiftCardTransaction;
            })
            .map(giftCardTransactionMapper::toDto);
    }

    /**
     * Get all the giftCardTransactions.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GiftCardTransactionDTO> findAll(Pageable pageable) {
        log.debug("Request to get all GiftCardTransactions");
        return giftCardTransactionRepository.findAll(pageable).map(giftCardTransactionMapper::toDto);
    }

    /**
     * Get one giftCardTransaction by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<GiftCardTransactionDTO> findOne(Long id) {
        log.debug("Request to get GiftCardTransaction : {}", id);
        return giftCardTransactionRepository.findById(id).map(giftCardTransactionMapper::toDto);
    }

    /**
     * Delete the giftCardTransaction by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete GiftCardTransaction : {}", id);
        giftCardTransactionRepository.deleteById(id);
        giftCardTransactionSearchRepository.deleteById(id);
    }

    /**
     * Search for the giftCardTransaction corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GiftCardTransactionDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of GiftCardTransactions for query {}", query);
        return giftCardTransactionSearchRepository.search(query, pageable).map(giftCardTransactionMapper::toDto);
    }
}
