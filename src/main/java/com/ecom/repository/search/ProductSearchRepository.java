package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.Product;
import com.ecom.repository.ProductRepository;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Data Elasticsearch repository for the {@link Product} entity.
 */
public interface ProductSearchRepository extends ElasticsearchRepository<Product, Long>, ProductSearchRepositoryInternal {}

interface ProductSearchRepositoryInternal {
    Page<Product> search(String query, Pageable pageable);

    Page<Product> search(Query query);

    void index(Product entity);
}

class ProductSearchRepositoryInternalImpl implements ProductSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final ProductRepository repository;

    ProductSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, ProductRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Product> search(String query, Pageable pageable) {
        NativeSearchQueryBuilder queryBuilder = new NativeSearchQueryBuilder().withQuery(queryStringQuery(query));

        // Handle sorting for text fields by using keyword subfields
        if (pageable.getSort().isSorted()) {
            for (Sort.Order order : pageable.getSort()) {
                String fieldName = order.getProperty();
                // Map text fields to their keyword subfields for sorting
                if (
                    "name".equals(fieldName) ||
                    "description".equals(fieldName) ||
                    "shortDescription".equals(fieldName) ||
                    "sku".equals(fieldName) ||
                    "barcode".equals(fieldName) ||
                    "tags".equals(fieldName) ||
                    "metaTitle".equals(fieldName) ||
                    "metaDescription".equals(fieldName) ||
                    "metaKeywords".equals(fieldName)
                ) {
                    fieldName = fieldName + ".keyword";
                }

                SortOrder sortOrder = order.getDirection().isAscending() ? SortOrder.ASC : SortOrder.DESC;
                queryBuilder.withSort(SortBuilders.fieldSort(fieldName).order(sortOrder));
            }
        }

        // Set pagination manually (without the original pageable that has the problematic sort)
        queryBuilder.withPageable(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));

        return search(queryBuilder.build());
    }

    @Override
    public Page<Product> search(Query query) {
        SearchHits<Product> searchHits = elasticsearchTemplate.search(query, Product.class);
        List<Product> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Product entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
