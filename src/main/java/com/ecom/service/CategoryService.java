package com.ecom.service;

import com.ecom.domain.Category;
import com.ecom.domain.User;
import com.ecom.domain.enumeration.CategoryType;
import com.ecom.repository.CategoryRepository;
import com.ecom.repository.search.CategorySearchRepository;
import com.ecom.service.dto.CategoryDTO;
import com.ecom.service.dto.CreateCategoryRequestDTO;
import com.ecom.service.dto.HomeCategoryDTO;
import com.ecom.service.dto.SubCategoryDTO;
import com.ecom.service.dto.UpdateCategoryRequestDTO;
import com.ecom.service.mapper.CategoryMapper;
import com.ecom.util.AppDataUtil;
import java.time.Instant;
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

    private final AppDataUtil appDataUtil;

    public CategoryService(
        CategoryRepository categoryRepository,
        CategoryMapper categoryMapper,
        CategorySearchRepository categorySearchRepository,
        AppDataUtil appDataUtil
    ) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.categorySearchRepository = categorySearchRepository;
        this.appDataUtil = appDataUtil;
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
     * Get all the categories with details.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CategoryDTO> findAllWithDetails(Pageable pageable) {
        log.debug("Request to get all Categories with details");
        return categoryRepository.findAllWithDetails(pageable).map(categoryMapper::toDto);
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

    /**
     * Create a new category with current user information.
     *
     * @param requestDTO the request DTO containing category details.
     * @return the persisted category DTO.
     */
    public CategoryDTO createCategory(CreateCategoryRequestDTO requestDTO) {
        log.debug("Request to create Category : {}", requestDTO);

        User currentUser = appDataUtil.getCurrentUserProfile().getUser();
        Category category = new Category();

        // Set common fields
        setCategoryFields(
            category,
            requestDTO.getName(),
            requestDTO.getDescription(),
            requestDTO.getImage(),
            requestDTO.getIsActive(),
            requestDTO.getCategoryType()
        );

        // Set audit fields for creation
        category.setCreatedDate(Instant.now());
        category.setCreatedBy(currentUser);

        // Set parent category if provided
        setParentCategory(category, requestDTO.getParentCategoryId());

        // Generate and set slug
        category.setSlug(generateSlug(requestDTO.getName()));

        return saveAndIndexCategory(category);
    }

    /**
     * Update an existing category.
     *
     * @param requestDTO the request DTO containing updated category details.
     * @return the updated category DTO.
     */
    public CategoryDTO updateCategory(UpdateCategoryRequestDTO requestDTO) {
        log.debug("Request to update Category : {}", requestDTO);

        Category category = categoryRepository
            .findById(requestDTO.getId())
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + requestDTO.getId()));

        User currentUser = appDataUtil.getCurrentUserProfile().getUser();

        // Set common fields
        setCategoryFields(
            category,
            requestDTO.getName(),
            requestDTO.getDescription(),
            requestDTO.getImage(),
            requestDTO.getIsActive(),
            requestDTO.getCategoryType()
        );

        // Set audit fields for update
        category.setModifiedDate(Instant.now());
        category.setModifiedBy(currentUser);

        // Set parent category if provided
        setParentCategory(category, requestDTO.getParentCategoryId());

        // Generate and set slug
        category.setSlug(generateSlug(requestDTO.getName()));

        return saveAndIndexCategory(category);
    }

    /**
     * Set common category fields.
     */
    private void setCategoryFields(
        Category category,
        String name,
        String description,
        String image,
        Boolean isActive,
        CategoryType categoryType
    ) {
        category.setName(name);
        category.setDescription(description);
        category.setImage(image);
        category.setIsActive(isActive);
        category.setCategoryType(categoryType);
    }

    /**
     * Set parent category if parentId is provided.
     */
    private void setParentCategory(Category category, Long parentCategoryId) {
        Optional.ofNullable(parentCategoryId).flatMap(categoryRepository::findById).ifPresent(category::setParent);
    }

    /**
     * Delete category with admin privileges - performs hard or soft delete based on relationships.
     *
     * @param id the id of the category to delete.
     * @return message indicating whether hard or soft delete was performed.
     */
    @Transactional
    public String deleteCategoryAdmin(Long id) {
        log.debug("Request to delete Category by admin : {}", id);

        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        User currentUser = appDataUtil.getCurrentUser();

        // Check if category has child categories or products
        boolean hasChildren = !category.getChildren().isEmpty();
        boolean hasProducts = !category.getProducts().isEmpty();

        if (hasChildren || hasProducts) {
            // Soft delete - set isActive to false and update audit fields
            category.setIsActive(false);
            category.setModifiedBy(currentUser);
            category.setModifiedDate(Instant.now());

            categoryRepository.save(category);
            categorySearchRepository.deleteById(id);

            return "Soft deleted successfully";
        } else {
            // Hard delete - completely remove from database
            categoryRepository.deleteById(id);
            categorySearchRepository.deleteById(id);

            return "Deleted successfully";
        }
    }

    /**
     * Generate slug from category name.
     */
    private String generateSlug(String name) {
        return name.toLowerCase().replaceAll("\\s+", "-");
    }

    /**
     * Save category and index for search.
     */
    private CategoryDTO saveAndIndexCategory(Category category) {
        Category savedCategory = categoryRepository.save(category);
        categorySearchRepository.index(savedCategory);
        return categoryMapper.toDto(savedCategory);
    }
}
