package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.Banner;
import com.ecom.repository.BannerRepository;
import com.ecom.repository.search.BannerSearchRepository;
import com.ecom.service.dto.BannerDTO;
import com.ecom.service.mapper.BannerMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Banner}.
 */
@Service
@Transactional
public class BannerService {

    private final Logger log = LoggerFactory.getLogger(BannerService.class);

    private final BannerRepository bannerRepository;

    private final BannerMapper bannerMapper;

    private final BannerSearchRepository bannerSearchRepository;

    public BannerService(BannerRepository bannerRepository, BannerMapper bannerMapper, BannerSearchRepository bannerSearchRepository) {
        this.bannerRepository = bannerRepository;
        this.bannerMapper = bannerMapper;
        this.bannerSearchRepository = bannerSearchRepository;
    }

    /**
     * Save a banner.
     *
     * @param bannerDTO the entity to save.
     * @return the persisted entity.
     */
    public BannerDTO save(BannerDTO bannerDTO) {
        log.debug("Request to save Banner : {}", bannerDTO);
        Banner banner = bannerMapper.toEntity(bannerDTO);
        banner = bannerRepository.save(banner);
        BannerDTO result = bannerMapper.toDto(banner);
        bannerSearchRepository.index(banner);
        return result;
    }

    /**
     * Update a banner.
     *
     * @param bannerDTO the entity to save.
     * @return the persisted entity.
     */
    public BannerDTO update(BannerDTO bannerDTO) {
        log.debug("Request to update Banner : {}", bannerDTO);
        Banner banner = bannerMapper.toEntity(bannerDTO);
        banner = bannerRepository.save(banner);
        BannerDTO result = bannerMapper.toDto(banner);
        bannerSearchRepository.index(banner);
        return result;
    }

    /**
     * Partially update a banner.
     *
     * @param bannerDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<BannerDTO> partialUpdate(BannerDTO bannerDTO) {
        log.debug("Request to partially update Banner : {}", bannerDTO);

        return bannerRepository
            .findById(bannerDTO.getId())
            .map(existingBanner -> {
                bannerMapper.partialUpdate(existingBanner, bannerDTO);

                return existingBanner;
            })
            .map(bannerRepository::save)
            .map(savedBanner -> {
                bannerSearchRepository.save(savedBanner);

                return savedBanner;
            })
            .map(bannerMapper::toDto);
    }

    /**
     * Get all the banners.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BannerDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Banners");
        return bannerRepository.findAll(pageable).map(bannerMapper::toDto);
    }

    /**
     * Get one banner by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BannerDTO> findOne(Long id) {
        log.debug("Request to get Banner : {}", id);
        return bannerRepository.findById(id).map(bannerMapper::toDto);
    }

    /**
     * Delete the banner by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Banner : {}", id);
        bannerRepository.deleteById(id);
        bannerSearchRepository.deleteById(id);
    }

    /**
     * Search for the banner corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BannerDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Banners for query {}", query);
        return bannerSearchRepository.search(query, pageable).map(bannerMapper::toDto);
    }

    /**
     * Get banners by position and active status.
     *
     * @param position the banner position.
     * @param isActive the active status.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public java.util.List<BannerDTO> findByPositionAndActive(String position, Boolean isActive) {
        log.debug("Request to get Banners by position {} and active status {}", position, isActive);
        return bannerRepository
            .findByPositionAndIsActive(position, isActive)
            .stream()
            .map(bannerMapper::toDto)
            .collect(java.util.stream.Collectors.toList());
    }
}
