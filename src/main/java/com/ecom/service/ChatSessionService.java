package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.ChatSession;
import com.ecom.repository.ChatSessionRepository;
import com.ecom.repository.search.ChatSessionSearchRepository;
import com.ecom.service.dto.ChatSessionDTO;
import com.ecom.service.mapper.ChatSessionMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link ChatSession}.
 */
@Service
@Transactional
public class ChatSessionService {

    private final Logger log = LoggerFactory.getLogger(ChatSessionService.class);

    private final ChatSessionRepository chatSessionRepository;

    private final ChatSessionMapper chatSessionMapper;

    private final ChatSessionSearchRepository chatSessionSearchRepository;

    public ChatSessionService(
        ChatSessionRepository chatSessionRepository,
        ChatSessionMapper chatSessionMapper,
        ChatSessionSearchRepository chatSessionSearchRepository
    ) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatSessionMapper = chatSessionMapper;
        this.chatSessionSearchRepository = chatSessionSearchRepository;
    }

    /**
     * Save a chatSession.
     *
     * @param chatSessionDTO the entity to save.
     * @return the persisted entity.
     */
    public ChatSessionDTO save(ChatSessionDTO chatSessionDTO) {
        log.debug("Request to save ChatSession : {}", chatSessionDTO);
        ChatSession chatSession = chatSessionMapper.toEntity(chatSessionDTO);
        chatSession = chatSessionRepository.save(chatSession);
        ChatSessionDTO result = chatSessionMapper.toDto(chatSession);
        chatSessionSearchRepository.index(chatSession);
        return result;
    }

    /**
     * Update a chatSession.
     *
     * @param chatSessionDTO the entity to save.
     * @return the persisted entity.
     */
    public ChatSessionDTO update(ChatSessionDTO chatSessionDTO) {
        log.debug("Request to update ChatSession : {}", chatSessionDTO);
        ChatSession chatSession = chatSessionMapper.toEntity(chatSessionDTO);
        chatSession = chatSessionRepository.save(chatSession);
        ChatSessionDTO result = chatSessionMapper.toDto(chatSession);
        chatSessionSearchRepository.index(chatSession);
        return result;
    }

    /**
     * Partially update a chatSession.
     *
     * @param chatSessionDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ChatSessionDTO> partialUpdate(ChatSessionDTO chatSessionDTO) {
        log.debug("Request to partially update ChatSession : {}", chatSessionDTO);

        return chatSessionRepository
            .findById(chatSessionDTO.getId())
            .map(existingChatSession -> {
                chatSessionMapper.partialUpdate(existingChatSession, chatSessionDTO);

                return existingChatSession;
            })
            .map(chatSessionRepository::save)
            .map(savedChatSession -> {
                chatSessionSearchRepository.save(savedChatSession);

                return savedChatSession;
            })
            .map(chatSessionMapper::toDto);
    }

    /**
     * Get all the chatSessions.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ChatSessionDTO> findAll(Pageable pageable) {
        log.debug("Request to get all ChatSessions");
        return chatSessionRepository.findAll(pageable).map(chatSessionMapper::toDto);
    }

    /**
     * Get one chatSession by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ChatSessionDTO> findOne(Long id) {
        log.debug("Request to get ChatSession : {}", id);
        return chatSessionRepository.findById(id).map(chatSessionMapper::toDto);
    }

    /**
     * Delete the chatSession by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete ChatSession : {}", id);
        chatSessionRepository.deleteById(id);
        chatSessionSearchRepository.deleteById(id);
    }

    /**
     * Search for the chatSession corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ChatSessionDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of ChatSessions for query {}", query);
        return chatSessionSearchRepository.search(query, pageable).map(chatSessionMapper::toDto);
    }
}
