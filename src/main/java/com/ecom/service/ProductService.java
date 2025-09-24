package com.ecom.service;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.domain.Product;
import com.ecom.domain.ProductAvailability;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductPrice;
import com.ecom.repository.ProductAvailabilityRepository;
import com.ecom.repository.ProductMediaRepository;
import com.ecom.repository.ProductPriceRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.search.ProductSearchRepository;
import com.ecom.service.ProductQueryService;
import com.ecom.service.criteria.ProductCriteria;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductDetailsDTO;
import com.ecom.service.dto.ProductPLPDTO;
import com.ecom.service.mapper.ProductMapper;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Product}.
 */
@Service
@Transactional
public class ProductService {

    private final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    private final ProductSearchRepository productSearchRepository;

    @Autowired
    private ProductPriceRepository productPriceRepository;

    @Autowired
    private ProductMediaRepository productMediaRepository;

    @Autowired
    private ProductAvailabilityRepository productAvailabilityRepository;

    public ProductService(
        ProductRepository productRepository,
        ProductMapper productMapper,
        ProductSearchRepository productSearchRepository
    ) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productSearchRepository = productSearchRepository;
    }

    /**
     * Save a product.
     *
     * @param productDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductDTO save(ProductDTO productDTO) {
        log.debug("Request to save Product : {}", productDTO);
        Product product = productMapper.toEntity(productDTO);
        product = productRepository.save(product);
        ProductDTO result = productMapper.toDto(product);
        productSearchRepository.index(product);
        return result;
    }

    /**
     * Update a product.
     *
     * @param productDTO the entity to save.
     * @return the persisted entity.
     */
    public ProductDTO update(ProductDTO productDTO) {
        log.debug("Request to update Product : {}", productDTO);
        Product product = productMapper.toEntity(productDTO);
        product = productRepository.save(product);
        ProductDTO result = productMapper.toDto(product);
        productSearchRepository.index(product);
        return result;
    }

    /**
     * Partially update a product.
     *
     * @param productDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ProductDTO> partialUpdate(ProductDTO productDTO) {
        log.debug("Request to partially update Product : {}", productDTO);

        return productRepository
            .findById(productDTO.getId())
            .map(existingProduct -> {
                productMapper.partialUpdate(existingProduct, productDTO);

                return existingProduct;
            })
            .map(productRepository::save)
            .map(savedProduct -> {
                productSearchRepository.save(savedProduct);

                return savedProduct;
            })
            .map(productMapper::toDto);
    }

    /**
     * Get all the products.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Products");
        return productRepository.findAll(pageable).map(productMapper::toDto);
    }

    /**
     * Get one product by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ProductDTO> findOne(Long id) {
        log.debug("Request to get Product : {}", id);
        return productRepository.findById(id).map(productMapper::toDto);
    }

    /**
     * Delete the product by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Product : {}", id);
        productRepository.deleteById(id);
        productSearchRepository.deleteById(id);
    }

    /**
     * Search for the product corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Products for query {}", query);
        return productSearchRepository.search(query, pageable).map(productMapper::toDto);
    }

    /**
     * Get product details by product id and country id.
     *
     * @param productId the id of the product.
     * @param countryId the id of the country.
     * @param productPriceRepository the product price repository.
     * @param productMediaRepository the product media repository.
     * @return the product details.
     */
    public Optional<ProductDetailsDTO> getProductDetailsByProductIdAndCountryId(Long productId, Long countryId) {
        Optional<ProductPrice> priceOpt = productPriceRepository.findActiveByProductIdAndCountryId(productId, countryId);
        if (priceOpt.isEmpty()) {
            return Optional.empty();
        }
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return Optional.empty();
        }
        Product product = productOpt.get();
        ProductPrice price = priceOpt.get();
        List<ProductMedia> mediaList = productMediaRepository.findByProductIdAndIsActiveOrderBySortOrderAsc(productId, true);
        ProductDetailsDTO dto = new ProductDetailsDTO();
        dto.id = product.getId();
        dto.name = product.getName();
        dto.description = product.getDescription();
        dto.shortDescription = product.getShortDescription();
        dto.minimumQuantity = product.getMinimumQuantity();
        dto.maximumQuantity = product.getMaximumQuantity();
        dto.stockStatus = product.getStockStatus() != null ? product.getStockStatus().name() : null;
        dto.totalReviews = product.getTotalReviews();
        dto.averageRating = product.getAverageRating();
        dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
        dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;
        dto.currency = price.getCurrency();
        dto.media = new java.util.ArrayList<>();
        for (ProductMedia m : mediaList) {
            ProductDetailsDTO.MediaDTO mediaDTO = new ProductDetailsDTO.MediaDTO();
            mediaDTO.mediaType = m.getMediaType() != null ? m.getMediaType().name() : null;
            mediaDTO.mediaUrl = m.getMediaUrl();
            mediaDTO.isMain = m.getIsMain() == null ? false : m.getIsMain();
            dto.media.add(mediaDTO);
        }
        return Optional.of(dto);
    }

    /**
     * Get product PLP by category id and country id.
     *
     * @param categoryId the id of the category.
     * @param countryId the id of the country.
     * @param pageable the pagination information.
     * @return the page of product PLP.
     */
    @Transactional(readOnly = true)
    public Page<ProductPLPDTO> getProductPLPByCategoryIdAndCountryId(Long categoryId, Long countryId, Pageable pageable) {
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        return products.map(product -> {
            ProductPLPDTO dto = new ProductPLPDTO();
            dto.id = product.getId();
            dto.name = product.getName();

            // Check product availability using ProductAvailability table
            Optional<ProductAvailability> availabilityOpt = productAvailabilityRepository.findByProductIdAndCountryId(
                product.getId(),
                countryId
            );
            dto.productAvailability = availabilityOpt.map(ProductAvailability::getIsAvailable).orElse(false);

            dto.totalReviews = product.getTotalReviews();

            // Get price
            Optional<ProductPrice> priceOpt = productPriceRepository.findActiveByProductIdAndCountryId(product.getId(), countryId);
            if (priceOpt.isPresent()) {
                ProductPrice price = priceOpt.get();
                dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
                dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;
                dto.currency = price.getCurrency();
            }

            // Get main media
            List<ProductMedia> mediaList = productMediaRepository.findMainByProductId(product.getId());
            if (!mediaList.isEmpty()) {
                dto.mediaUrl = mediaList.get(0).getMediaUrl();
            }

            // Average rating
            dto.averageRating = product.getAverageRating();

            return dto;
        });
    }

    /**
     * Reindex all products in Elasticsearch.
     * This method should be called when setting up Elasticsearch with existing data.
     */
    @Transactional(readOnly = true)
    public void reindexAllProducts() {
        log.info("Starting reindexing of all products");
        List<Product> products = productRepository.findAll();
        log.info("Found {} products to reindex", products.size());

        for (Product product : products) {
            try {
                productSearchRepository.index(product);
                log.debug("Reindexed product: {}", product.getId());
            } catch (Exception e) {
                log.error("Failed to reindex product {}: {}", product.getId(), e.getMessage());
            }
        }
        log.info("Completed reindexing of all products");
    }
}
