package com.ecom.web.rest;

import static org.elasticsearch.index.query.QueryBuilders.*;

import com.ecom.config.Constants;
import com.ecom.domain.ProductAvailability;
import com.ecom.domain.ProductMedia;
import com.ecom.domain.ProductPrice;
import com.ecom.repository.ProductAvailabilityRepository;
import com.ecom.repository.ProductMediaRepository;
import com.ecom.repository.ProductPriceRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.service.ProductQueryService;
import com.ecom.service.ProductService;
import com.ecom.service.criteria.ProductCriteria;
import com.ecom.service.dto.ProductDTO;
import com.ecom.service.dto.ProductDetailsDTO;
import com.ecom.service.dto.ProductPLPDTO;
import com.ecom.util.AppHelperUtil;
import com.ecom.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.StreamSupport;
import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.ecom.domain.Product}.
 */
@RestController
@RequestMapping("/api")
public class ProductResource {

    private final Logger log = LoggerFactory.getLogger(ProductResource.class);

    private static final String ENTITY_NAME = "product";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProductService productService;

    private final ProductRepository productRepository;

    private final ProductQueryService productQueryService;

    private final ProductPriceRepository productPriceRepository;

    private final ProductMediaRepository productMediaRepository;

    private final ProductAvailabilityRepository productAvailabilityRepository;

    public ProductResource(
        ProductService productService,
        ProductRepository productRepository,
        ProductQueryService productQueryService,
        ProductPriceRepository productPriceRepository,
        ProductMediaRepository productMediaRepository,
        ProductAvailabilityRepository productAvailabilityRepository
    ) {
        this.productService = productService;
        this.productRepository = productRepository;
        this.productQueryService = productQueryService;
        this.productPriceRepository = productPriceRepository;
        this.productMediaRepository = productMediaRepository;
        this.productAvailabilityRepository = productAvailabilityRepository;
    }

    /**
     * {@code POST  /products} : Create a new product.
     *
     * @param productDTO the productDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new productDTO, or with status {@code 400 (Bad Request)} if the product has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/products")
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) throws URISyntaxException {
        log.debug("REST request to save Product : {}", productDTO);
        if (productDTO.getId() != null) {
            throw new BadRequestAlertException("A new product cannot already have an ID", ENTITY_NAME, "idexists");
        }
        ProductDTO result = productService.save(productDTO);
        return ResponseEntity
            .created(new URI("/api/products/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /products/:id} : Updates an existing product.
     *
     * @param id the id of the productDTO to save.
     * @param productDTO the productDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productDTO,
     * or with status {@code 400 (Bad Request)} if the productDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the productDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/products/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProductDTO productDTO
    ) throws URISyntaxException {
        log.debug("REST request to update Product : {}, {}", id, productDTO);
        if (productDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        ProductDTO result = productService.update(productDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /products/:id} : Partial updates given fields of an existing product, field will ignore if it is null
     *
     * @param id the id of the productDTO to save.
     * @param productDTO the productDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated productDTO,
     * or with status {@code 400 (Bad Request)} if the productDTO is not valid,
     * or with status {@code 404 (Not Found)} if the productDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the productDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/products/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ProductDTO> partialUpdateProduct(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProductDTO productDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update Product partially : {}, {}", id, productDTO);
        if (productDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, productDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!productRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ProductDTO> result = productService.partialUpdate(productDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, productDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /products} : get all the products.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of products in body.
     */
    @GetMapping("/products")
    public ResponseEntity<List<ProductDTO>> getAllProducts(
        ProductCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable
    ) {
        log.debug("REST request to get Products by criteria: {}", criteria);
        Page<ProductDTO> page = productQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /products/count} : count all the products.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/products/count")
    public ResponseEntity<Long> countProducts(ProductCriteria criteria) {
        log.debug("REST request to count Products by criteria: {}", criteria);
        return ResponseEntity.ok().body(productQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /products/:id} : get the "id" product.
     *
     * @param id the id of the productDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the productDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/products/{id}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long id) {
        log.debug("REST request to get Product : {}", id);
        Optional<ProductDTO> productDTO = productService.findOne(id);
        return ResponseUtil.wrapOrNotFound(productDTO);
    }

    /**
     * {@code DELETE  /products/:id} : delete the "id" product.
     *
     * @param id the id of the productDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.debug("REST request to delete Product : {}", id);
        productService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /_search/products?query=:query} : search for the product corresponding
     * to the query.
     *
     * @param query the query of the product search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search/products")
    public ResponseEntity<Object> searchProducts(
        @RequestParam String query,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable,
        @RequestParam(required = true, name = "countryId") Long countryId
    ) {
        log.debug("REST request to search for a page of Products for query {}", query);
        Page<ProductDTO> searchResults = productService.search(query, pageable);

        Page<ProductPLPDTO> plpPage = searchResults.map(productDTO -> {
            ProductPLPDTO dto = new ProductPLPDTO();
            dto.id = productDTO.getId();
            dto.name = productDTO.getName();

            // Check product availability using ProductAvailability table
            Optional<ProductAvailability> availabilityOpt = productAvailabilityRepository.findByProductIdAndCountryId(
                productDTO.getId(),
                countryId
            );
            dto.productAvailability = availabilityOpt.map(ProductAvailability::getIsAvailable).orElse(false);

            dto.totalReviews = productDTO.getTotalReviews();

            // Get price
            Optional<ProductPrice> priceOpt = productPriceRepository.findActiveByProductIdAndCountryId(productDTO.getId(), countryId);
            if (priceOpt.isPresent()) {
                ProductPrice price = priceOpt.get();
                dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
                dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;
                dto.currency = price.getCurrency();
            }

            // Get main media
            List<ProductMedia> mediaList = productMediaRepository.findMainByProductId(productDTO.getId());
            if (!mediaList.isEmpty()) {
                dto.mediaUrl = mediaList.get(0).getMediaUrl();
            }

            // Average rating
            dto.averageRating = productDTO.getAverageRating();

            return dto;
        });

        // build pagination headers and ApiResponseDTO
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), plpPage);
        return AppHelperUtil.prepareSuccessResponse(
            Constants.HTTP_OK,
            new org.springframework.data.domain.PageImpl<>(plpPage.getContent(), pageable, plpPage.getTotalElements())
        );
    }

    @GetMapping("/product/details")
    public ResponseEntity<Object> getProductDetails(
        @RequestParam(required = true, name = "productId") Long productId,
        @RequestParam(required = true, name = "countryId") Long countryId
    ) {
        Optional<ProductDetailsDTO> dto = productService.getProductDetailsByProductIdAndCountryId(productId, countryId);
        if (dto.isEmpty()) {
            return AppHelperUtil.prepareErrorResponse(Constants.HTTP_NOT_FOUND, Constants.NO_DATA_FOUND_MSG);
        }

        return AppHelperUtil.prepareSuccessResponse(Constants.HTTP_OK, dto);
    }

    /**
     * PLP endpoint - get products list for a category filtered by ProductCriteria and countryId for prices.
     * Authentication not required.
     */
    @GetMapping("/products/plp")
    public ResponseEntity<Object> getProductsPlp(
        @org.springdoc.api.annotations.ParameterObject ProductCriteria criteria,
        @org.springdoc.api.annotations.ParameterObject Pageable pageable,
        @RequestParam(required = false, name = "categoryId") Long categoryId,
        @RequestParam(required = true, name = "countryId") Long countryId
    ) {
        // Accept either JHipster Criteria style (categoryId.equals=...) or legacy/simple ?categoryId=1
        if (criteria == null) {
            criteria = new ProductCriteria();
        }
        // If criteria doesn't contain categoryId.equals, but the caller provided a simple categoryId param, apply it.
        if ((criteria.getCategoryId() == null || criteria.getCategoryId().getEquals() == null)) {
            if (categoryId != null) {
                tech.jhipster.service.filter.LongFilter lf = new tech.jhipster.service.filter.LongFilter();
                lf.setEquals(categoryId);
                criteria.setCategoryId(lf);
            } else {
                throw new BadRequestAlertException("categoryId is required", ENTITY_NAME, "categoryIdrequired");
            }
        }
        Long categoryIdVal = criteria.getCategoryId().getEquals();

        Page<ProductDTO> filteredProducts = productQueryService.findByCriteria(criteria, pageable);

        Page<ProductPLPDTO> plpPage = filteredProducts.map(productDTO -> {
            ProductPLPDTO dto = new ProductPLPDTO();
            dto.id = productDTO.getId();
            dto.name = productDTO.getName();

            // Check product availability using ProductAvailability table
            Optional<ProductAvailability> availabilityOpt = productAvailabilityRepository.findByProductIdAndCountryId(
                productDTO.getId(),
                countryId
            );
            dto.productAvailability = availabilityOpt.map(ProductAvailability::getIsAvailable).orElse(false);

            dto.totalReviews = productDTO.getTotalReviews();

            // Get price
            Optional<ProductPrice> priceOpt = productPriceRepository.findActiveByProductIdAndCountryId(productDTO.getId(), countryId);
            if (priceOpt.isPresent()) {
                ProductPrice price = priceOpt.get();
                dto.basePrice = price.getBasePrice() != null ? price.getBasePrice().doubleValue() : null;
                dto.discountPrice = price.getDiscountPrice() != null ? price.getDiscountPrice().doubleValue() : null;
                dto.currency = price.getCurrency();
            }

            // Get main media
            List<ProductMedia> mediaList = productMediaRepository.findMainByProductId(productDTO.getId());
            if (!mediaList.isEmpty()) {
                dto.mediaUrl = mediaList.get(0).getMediaUrl();
            }

            // Average rating
            dto.averageRating = productDTO.getAverageRating();

            return dto;
        });

        // build pagination headers and ApiResponseDTO
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), plpPage);
        return AppHelperUtil.prepareSuccessResponse(
            Constants.HTTP_OK,
            new org.springframework.data.domain.PageImpl<>(plpPage.getContent(), pageable, plpPage.getTotalElements())
        );
    }

    /**
     * {@code POST /api/products/reindex} : Reindex all products in Elasticsearch.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)}.
     */
    @PostMapping("/products/reindex")
    public ResponseEntity<Void> reindexProducts() {
        log.debug("REST request to reindex all products");
        productService.reindexAllProducts();
        return ResponseEntity.ok().build();
    }
}
