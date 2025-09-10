package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.UserRole;
import com.ecom.repository.UserRoleRepository;
import com.ecom.repository.search.UserRoleSearchRepository;
import com.ecom.service.dto.UserRoleDTO;
import com.ecom.service.mapper.UserRoleMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link UserRole}.
 */
@Service
@Transactional
public class UserRoleService {

    private final Logger log = LoggerFactory.getLogger(UserRoleService.class);

    private final UserRoleRepository userRoleRepository;

    private final UserRoleMapper userRoleMapper;

    private final UserRoleSearchRepository userRoleSearchRepository;

    public UserRoleService(
        UserRoleRepository userRoleRepository,
        UserRoleMapper userRoleMapper,
        UserRoleSearchRepository userRoleSearchRepository
    ) {
        this.userRoleRepository = userRoleRepository;
        this.userRoleMapper = userRoleMapper;
        this.userRoleSearchRepository = userRoleSearchRepository;
    }

    /**
     * Save a userRole.
     *
     * @param userRoleDTO the entity to save.
     * @return the persisted entity.
     */
    public UserRoleDTO save(UserRoleDTO userRoleDTO) {
        log.debug("Request to save UserRole : {}", userRoleDTO);
        UserRole userRole = userRoleMapper.toEntity(userRoleDTO);
        userRole = userRoleRepository.save(userRole);
        UserRoleDTO result = userRoleMapper.toDto(userRole);
        userRoleSearchRepository.index(userRole);
        return result;
    }

    /**
     * Update a userRole.
     *
     * @param userRoleDTO the entity to save.
     * @return the persisted entity.
     */
    public UserRoleDTO update(UserRoleDTO userRoleDTO) {
        log.debug("Request to update UserRole : {}", userRoleDTO);
        UserRole userRole = userRoleMapper.toEntity(userRoleDTO);
        userRole = userRoleRepository.save(userRole);
        UserRoleDTO result = userRoleMapper.toDto(userRole);
        userRoleSearchRepository.index(userRole);
        return result;
    }

    /**
     * Partially update a userRole.
     *
     * @param userRoleDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<UserRoleDTO> partialUpdate(UserRoleDTO userRoleDTO) {
        log.debug("Request to partially update UserRole : {}", userRoleDTO);

        return userRoleRepository
            .findById(userRoleDTO.getId())
            .map(existingUserRole -> {
                userRoleMapper.partialUpdate(existingUserRole, userRoleDTO);

                return existingUserRole;
            })
            .map(userRoleRepository::save)
            .map(savedUserRole -> {
                userRoleSearchRepository.save(savedUserRole);

                return savedUserRole;
            })
            .map(userRoleMapper::toDto);
    }

    /**
     * Get all the userRoles.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<UserRoleDTO> findAll(Pageable pageable) {
        log.debug("Request to get all UserRoles");
        return userRoleRepository.findAll(pageable).map(userRoleMapper::toDto);
    }

    /**
     * Get one userRole by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<UserRoleDTO> findOne(Long id) {
        log.debug("Request to get UserRole : {}", id);
        return userRoleRepository.findById(id).map(userRoleMapper::toDto);
    }

    /**
     * Delete the userRole by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete UserRole : {}", id);
        userRoleRepository.deleteById(id);
        userRoleSearchRepository.deleteById(id);
    }

    /**
     * Search for the userRole corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<UserRoleDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of UserRoles for query {}", query);
        return userRoleSearchRepository.search(query, pageable).map(userRoleMapper::toDto);
    }
}
