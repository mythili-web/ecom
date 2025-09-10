package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ReviewResponse;
import com.ecom.repository.ReviewResponseRepository;
import com.ecom.repository.search.ReviewResponseSearchRepository;
import com.ecom.service.dto.ReviewResponseDTO;
import com.ecom.service.mapper.ReviewResponseMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ReviewResponse}.
 */
@Service
@Transactional
public class ReviewResponseService {

    private final Logger log = LoggerFactory.getLogger(ReviewResponseService.class);

    private final ReviewResponseRepository reviewResponseRepository;

    private final ReviewResponseMapper reviewResponseMapper;

    private final ReviewResponseSearchRepository reviewResponseSearchRepository;

    public ReviewResponseService(
        ReviewResponseRepository reviewResponseRepository,
        ReviewResponseMapper reviewResponseMapper,
        ReviewResponseSearchRepository reviewResponseSearchRepository
    ) {
        this.reviewResponseRepository = reviewResponseRepository;
        this.reviewResponseMapper = reviewResponseMapper;
        this.reviewResponseSearchRepository = reviewResponseSearchRepository;
    }

    /**
     * Save a reviewResponse.
     *
     * @param reviewResponseDTO the entity to save.
     * @return the persisted entity.
     */
    public ReviewResponseDTO save(ReviewResponseDTO reviewResponseDTO) {
        log.debug("Request to save ReviewResponse : {}", reviewResponseDTO);
        ReviewResponse reviewResponse = reviewResponseMapper.toEntity(reviewResponseDTO);
        reviewResponse = reviewResponseRepository.save(reviewResponse);
        ReviewResponseDTO result = reviewResponseMapper.toDto(reviewResponse);
        reviewResponseSearchRepository.index(reviewResponse);
        return result;
    }

    /**
     * Update a reviewResponse.
     *
     * @param reviewResponseDTO the entity to save.
     * @return the persisted entity.
     */
    public ReviewResponseDTO update(ReviewResponseDTO reviewResponseDTO) {
        log.debug("Request to update ReviewResponse : {}", reviewResponseDTO);
        ReviewResponse reviewResponse = reviewResponseMapper.toEntity(reviewResponseDTO);
        reviewResponse = reviewResponseRepository.save(reviewResponse);
        ReviewResponseDTO result = reviewResponseMapper.toDto(reviewResponse);
        reviewResponseSearchRepository.index(reviewResponse);
        return result;
    }

    /**
     * Partially update a reviewResponse.
     *
     * @param reviewResponseDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ReviewResponseDTO> partialUpdate(ReviewResponseDTO reviewResponseDTO) {
        log.debug("Request to partially update ReviewResponse : {}", reviewResponseDTO);

        return reviewResponseRepository
            .findById(reviewResponseDTO.getId())
            .map(existingReviewResponse -> {
                reviewResponseMapper.partialUpdate(existingReviewResponse, reviewResponseDTO);

                return existingReviewResponse;
            })
            .map(reviewResponseRepository::save)
            .map(savedReviewResponse -> {
                reviewResponseSearchRepository.save(savedReviewResponse);

                return savedReviewResponse;
            })
            .map(reviewResponseMapper::toDto);
    }

    /**
     * Get all the reviewResponses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReviewResponseDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ReviewResponses");
        return reviewResponseRepository.findAll(pageable).map(reviewResponseMapper::toDto);
    }

    /**
     * Get one reviewResponse by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ReviewResponseDTO> findOne(Long id) {
        log.debug("Request to get ReviewResponse : {}", id);
        return reviewResponseRepository.findById(id).map(reviewResponseMapper::toDto);
    }

    /**
     * Delete the reviewResponse by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ReviewResponse : {}", id);
        reviewResponseRepository.deleteById(id);
        reviewResponseSearchRepository.deleteById(id);
    }

    /**
     * Search for the reviewResponse corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ReviewResponseDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ReviewResponses for query {}", query);
        return reviewResponseSearchRepository.search(query, pageable).map(reviewResponseMapper::toDto);
    }
}
