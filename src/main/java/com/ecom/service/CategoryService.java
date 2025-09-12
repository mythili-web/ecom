package com.ecom.service;

import com.ecom.domain.Category;
import com.ecom.repository.CategoryRepository;
import com.ecom.repository.search.CategorySearchRepository;
import com.ecom.service.dto.CategoryDTO;
import com.ecom.service.dto.HomeCategoryDTO;
import com.ecom.service.dto.SubCategoryDTO;
import com.ecom.service.mapper.CategoryMapper;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Category}.
 */
@Service
@Transactional
public class CategoryService {

    private final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;

    private final CategoryMapper categoryMapper;

    private final CategorySearchRepository categorySearchRepository;

    public CategoryService(
        CategoryRepository categoryRepository,
        CategoryMapper categoryMapper,
        CategorySearchRepository categorySearchRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.categorySearchRepository = categorySearchRepository;
    }

    /**
     * Save a category.
     *
     * @param categoryDTO the entity to save.
     * @return the persisted entity.
     */
    public CategoryDTO save(CategoryDTO categoryDTO) {
        log.debug("Request to save Category : {}", categoryDTO);
        Category category = categoryMapper.toEntity(categoryDTO);
        category = categoryRepository.save(category);
        CategoryDTO result = categoryMapper.toDto(category);
        categorySearchRepository.index(category);
        return result;
    }

    /**
     * Update a category.
     *
     * @param categoryDTO the entity to save.
     * @return the persisted entity.
     */
    public CategoryDTO update(CategoryDTO categoryDTO) {
        log.debug("Request to update Category : {}", categoryDTO);
        Category category = categoryMapper.toEntity(categoryDTO);
        category = categoryRepository.save(category);
        CategoryDTO result = categoryMapper.toDto(category);
        categorySearchRepository.index(category);
        return result;
    }

    /**
     * Partially update a category.
     *
     * @param categoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CategoryDTO> partialUpdate(CategoryDTO categoryDTO) {
        log.debug("Request to partially update Category : {}", categoryDTO);

        return categoryRepository
            .findById(categoryDTO.getId())
            .map(existingCategory -> {
                categoryMapper.partialUpdate(existingCategory, categoryDTO);

                return existingCategory;
            })
            .map(categoryRepository::save)
            .map(savedCategory -> {
                categorySearchRepository.save(savedCategory);

                return savedCategory;
            })
            .map(categoryMapper::toDto);
    }

    /**
     * Get all the categories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CategoryDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Categories");
        return categoryRepository.findAll(pageable).map(categoryMapper::toDto);
    }

    /**
     * Get one category by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CategoryDTO> findOne(Long id) {
        log.debug("Request to get Category : {}", id);
        return categoryRepository.findById(id).map(categoryMapper::toDto);
    }

    /**
     * Delete the category by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Category : {}", id);
        categoryRepository.deleteById(id);
        categorySearchRepository.deleteById(id);
    }

    /**
     * Search for the category corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CategoryDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Categories for query {}", query);
        return categorySearchRepository.search(query, pageable).map(categoryMapper::toDto);
    }

    /**
     * Fetch parent categories and their subcategories for home page.
     * Parent: isActive=true, categoryType=PRODUCT_CATEGORY, parent=null
     * Sub: isActive=true, categoryType=PRODUCT_CATEGORY, parent=parentId
     * @return List of parent categories with subcategories
     */
    @Transactional(readOnly = true)
    public List<HomeCategoryDTO> getHomeCategories() {
        List<Category> parentCategories = categoryRepository
            .findAll()
            .stream()
            .filter(c -> Boolean.TRUE.equals(c.getIsActive()))
            .filter(c -> c.getCategoryType() == com.ecom.domain.enumeration.CategoryType.PRODUCT_CATEGORY)
            .filter(c -> c.getParent() == null)
            .collect(java.util.stream.Collectors.toList());

        List<HomeCategoryDTO> result = new java.util.ArrayList<>();
        for (Category parent : parentCategories) {
            HomeCategoryDTO dto = new HomeCategoryDTO();
            dto.setId(parent.getId());
            dto.setName(parent.getName());

            List<SubCategoryDTO> subcategories = parent
                .getChildren()
                .stream()
                .filter(sub -> Boolean.TRUE.equals(sub.getIsActive()))
                .filter(sub -> sub.getCategoryType() == com.ecom.domain.enumeration.CategoryType.PRODUCT_CATEGORY)
                .map(sub -> new SubCategoryDTO(sub.getId(), sub.getName()))
                .collect(java.util.stream.Collectors.toList());
            dto.setSubcategories(subcategories);
            result.add(dto);
        }
        return result;
    }
}
