package com.ecom.service;

import com.ecom.domain.Product;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductPrice;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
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

    private final ProductQueryService productQueryService;

    @Autowired
    private ProductPriceRepository productPriceRepository;

    @Autowired
    private ProductMediaRepository productMediaRepository;

    public ProductService(
        ProductRepository productRepository,
        ProductMapper productMapper,
        ProductSearchRepository productSearchRepository,
        ProductQueryService productQueryService
    ) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productSearchRepository = productSearchRepository;
        this.productQueryService = productQueryService;
    }

    /**
     * Evaluate a BigDecimalFilter against a BigDecimal value.
     * Supports equals, greaterThanOrEqual, lessThanOrEqual, in, specified.
     */
    private boolean matchesDiscountPriceFilter(tech.jhipster.service.filter.BigDecimalFilter filter, BigDecimal value) {
        if (filter == null) {
            return true;
        }
        // specified
        if (filter.getSpecified() != null) {
            boolean specified = filter.getSpecified();
            if (specified && value == null) return false;
            if (!specified && value != null) return false;
        }
        if (value == null) {
            // If no value and filter has other constraints, it won't match
            if (
                filter.getEquals() != null ||
                filter.getGreaterThanOrEqual() != null ||
                filter.getLessThanOrEqual() != null ||
                filter.getIn() != null
            ) return false;
            return true;
        }
        // equals
        if (filter.getEquals() != null) {
            return value.compareTo(filter.getEquals()) == 0;
        }
        // greaterThanOrEqual
        if (filter.getGreaterThanOrEqual() != null) {
            if (value.compareTo(filter.getGreaterThanOrEqual()) < 0) return false;
        }
        // lessThanOrEqual
        if (filter.getLessThanOrEqual() != null) {
            if (value.compareTo(filter.getLessThanOrEqual()) > 0) return false;
        }
        // in
        if (filter.getIn() != null && !filter.getIn().isEmpty()) {
            boolean found = false;
            for (BigDecimal v : filter.getIn()) {
                if (value.compareTo(v) == 0) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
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
     * Search products PLP by query and country id.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @param countryId the id of the country for pricing.
     * @return the page of product PLP.
     */
    @Transactional(readOnly = true)
    public Page<ProductPLPDTO> findSearchProductsPlp(String query, Pageable pageable, Long countryId) {
        Page<ProductDTO> products = productSearchRepository.search(query, pageable).map(productMapper::toDto);
        List<ProductPLPDTO> plpList = products
            .stream()
            .map(productDTO -> {
                // Get price first to check availability
                Optional<ProductPrice> priceOpt = productPriceRepository.findAvailableByProductIdAndCountryId(
                    productDTO.getId(),
                    countryId
                );
                if (priceOpt.isEmpty()) {
                    return null; // Skip products without available prices
                }

                ProductPrice price = priceOpt.get();

                // Check date availability
                LocalDate today = LocalDate.now(ZoneOffset.UTC);
                LocalDate fromDate = price.getAvailableFromDate() != null
                    ? price.getAvailableFromDate().atZone(ZoneOffset.UTC).toLocalDate()
                    : null;
                if (fromDate != null && today.isBefore(fromDate)) {
                    return null; // Product not yet available
                }
                LocalDate toDate = price.getAvailableToDate() != null
                    ? price.getAvailableToDate().atZone(ZoneOffset.UTC).toLocalDate()
                    : null;
                if (toDate != null && today.isAfter(toDate)) {
                    return null; // Product no longer available
                }

                // Apply discountPrice criteria filters if provided (ProductCriteria not available here for search; skipping)

                ProductPLPDTO dto = new ProductPLPDTO();
                dto.id = productDTO.getId();
                dto.name = productDTO.getName();

                dto.totalReviews = productDTO.getTotalReviews();

                // Set price
                dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
                dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;

                // Set currency from country
                dto.currency = price.getCountry() != null ? price.getCountry().getCurrency() : null;

                // Set product availability
                dto.productAvailability = price.getIsAvailable();

                // Get main media
                dto.mediaUrl = productDTO.getMainImageUrl();

                // Average rating
                dto.averageRating = productDTO.getAverageRating();

                return dto;
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        return new PageImpl<>(plpList, pageable, plpList.size());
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
        Optional<ProductPrice> priceOpt = productPriceRepository.findAvailableByProductIdAndCountryId(productId, countryId);
        if (priceOpt.isEmpty()) {
            return Optional.empty();
        }
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return Optional.empty();
        }
        Product product = productOpt.get();
        ProductPrice price = priceOpt.get();

        // Check date availability
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate fromDate = price.getAvailableFromDate() != null
            ? price.getAvailableFromDate().atZone(ZoneOffset.UTC).toLocalDate()
            : null;
        if (fromDate != null && today.isBefore(fromDate)) {
            return Optional.empty(); // Product not yet available
        }
        LocalDate toDate = price.getAvailableToDate() != null ? price.getAvailableToDate().atZone(ZoneOffset.UTC).toLocalDate() : null;
        if (toDate != null && today.isAfter(toDate)) {
            return Optional.empty(); // Product no longer available
        }

        List<ProductMedia> mediaList = productMediaRepository.findByProductIdAndIsActiveOrderBySortOrderAsc(productId, true);
        ProductDetailsDTO dto = new ProductDetailsDTO();
        dto.id = product.getId();
        dto.name = product.getName();
        dto.description = product.getDescription();
        dto.shortDescription = product.getShortDescription();
        dto.minimumQuantity = product.getMinimumQuantity();
        dto.maximumQuantity = product.getMaximumQuantity();
        dto.stockStatus = price.getStockStatus() != null ? price.getStockStatus().name() : null;
        dto.totalReviews = product.getTotalReviews();
        dto.averageRating = product.getAverageRating();
        dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
        dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;
        dto.currency = price.getCountry() != null ? price.getCountry().getCurrency() : null;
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
     * Get product PLP by criteria and country id.
     *
     * @param criteria the criteria to filter products.
     * @param pageable the pagination information.
     * @param countryId the id of the country for pricing.
     * @return the page of product PLP.
     */
    @Transactional(readOnly = true)
    public Page<ProductPLPDTO> findProductsPlp(ProductCriteria criteria, Pageable pageable, Long countryId) {
        // If a discountPrice criteria is provided, we need to apply pricing filters
        // after resolving the per-country ProductPrice. The QueryService specification
        // intentionally does NOT include discountPrice, so DB paging would happen
        // before we remove non-matching products. To keep pagination consistent we
        // must fetch all matching ProductDTOs (unpaged), apply the service-level
        // filtering, and then page the filtered list in-memory.
        if (criteria != null && criteria.getDiscountPrice() != null) {
            List<ProductDTO> allProducts = productQueryService.findByCriteria(criteria);
            List<ProductPLPDTO> filtered = allProducts
                .stream()
                .map(productDTO -> {
                    // Get price first to check availability
                    Optional<ProductPrice> priceOpt = productPriceRepository.findAvailableByProductIdAndCountryId(
                        productDTO.getId(),
                        countryId
                    );
                    if (priceOpt.isEmpty()) {
                        return null; // Skip products without available prices
                    }

                    ProductPrice price = priceOpt.get();

                    // Check date availability
                    // LocalDate today = LocalDate.now(ZoneOffset.UTC);
                    // LocalDate fromDate = price.getAvailableFromDate() != null ? price.getAvailableFromDate().atZone(ZoneOffset.UTC).toLocalDate() : null;
                    // if (fromDate != null && today.isBefore(fromDate)) {
                    //     return null; // Product not yet available
                    // }
                    // LocalDate toDate = price.getAvailableToDate() != null ? price.getAvailableToDate().atZone(ZoneOffset.UTC).toLocalDate() : null;
                    // if (toDate != null && today.isAfter(toDate)) {
                    //     return null; // Product no longer available
                    // }

                    // Apply discountPrice criteria against the resolved price
                    if (!matchesDiscountPriceFilter(criteria.getDiscountPrice(), price.getDiscountPrice())) {
                        return null;
                    }

                    ProductPLPDTO dto = new ProductPLPDTO();
                    dto.id = productDTO.getId();
                    dto.name = productDTO.getName();

                    dto.totalReviews = productDTO.getTotalReviews();

                    // Set price
                    dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
                    dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;

                    // Set currency from country
                    dto.currency = price.getCountry() != null ? price.getCountry().getCurrency() : null;

                    // Set product availability
                    dto.productAvailability = price.getIsAvailable();

                    // Get main media
                    dto.mediaUrl = productDTO.getMainImageUrl();

                    // Average rating
                    dto.averageRating = productDTO.getAverageRating();

                    return dto;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

            // In-memory pagination
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), filtered.size());
            List<ProductPLPDTO> pageContent = start <= end ? filtered.subList(start, end) : java.util.Collections.emptyList();
            return new PageImpl<>(pageContent, pageable, filtered.size());
        }

        // Default path: no discountPrice criteria — let QueryService page at DB level
        Page<ProductDTO> products = productQueryService.findByCriteria(criteria, pageable);
        List<ProductPLPDTO> plpList = products
            .stream()
            .map(productDTO -> {
                // Get price first to check availability
                Optional<ProductPrice> priceOpt = productPriceRepository.findAvailableByProductIdAndCountryId(
                    productDTO.getId(),
                    countryId
                );
                if (priceOpt.isEmpty()) {
                    return null; // Skip products without available prices
                }

                ProductPrice price = priceOpt.get();

                // Check date availability
                LocalDate today = LocalDate.now(ZoneOffset.UTC);
                LocalDate fromDate = price.getAvailableFromDate() != null
                    ? price.getAvailableFromDate().atZone(ZoneOffset.UTC).toLocalDate()
                    : null;
                if (fromDate != null && today.isBefore(fromDate)) {
                    return null; // Product not yet available
                }
                LocalDate toDate = price.getAvailableToDate() != null
                    ? price.getAvailableToDate().atZone(ZoneOffset.UTC).toLocalDate()
                    : null;
                if (toDate != null && today.isAfter(toDate)) {
                    return null; // Product no longer available
                }

                ProductPLPDTO dto = new ProductPLPDTO();
                dto.id = productDTO.getId();
                dto.name = productDTO.getName();

                dto.totalReviews = productDTO.getTotalReviews();

                // Set price
                dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
                dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;

                // Set currency from country
                dto.currency = price.getCountry() != null ? price.getCountry().getCurrency() : null;

                // Set product availability
                dto.productAvailability = price.getIsAvailable();

                // Get main media
                dto.mediaUrl = productDTO.getMainImageUrl();

                // Average rating
                dto.averageRating = productDTO.getAverageRating();

                return dto;
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        return new PageImpl<>(plpList, pageable, products.getTotalElements());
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

            dto.totalReviews = product.getTotalReviews();

            // Get price
            Optional<ProductPrice> priceOpt = productPriceRepository.findAvailableByProductIdAndCountryId(product.getId(), countryId);
            if (priceOpt.isPresent()) {
                ProductPrice price = priceOpt.get();
                dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
                dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;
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
