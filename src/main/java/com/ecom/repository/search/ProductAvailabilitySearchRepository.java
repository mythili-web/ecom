package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.ProductAvailability;
import com.ecom.repository.ProductAvailabilityRepository;
import java.util.List;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.elasticsearch.search.sort.SortBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
 * Spring Data Elasticsearch repository for the {@link ProductAvailability} entity.
 */
public interface ProductAvailabilitySearchRepository
    extends ElasticsearchRepository<ProductAvailability, Long>, ProductAvailabilitySearchRepositoryInternal {}

interface ProductAvailabilitySearchRepositoryInternal {
    Page<ProductAvailability> search(String query, Pageable pageable);

    Page<ProductAvailability> search(Query query);

    void index(ProductAvailability entity);
}

class ProductAvailabilitySearchRepositoryInternalImpl implements ProductAvailabilitySearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final ProductAvailabilityRepository repository;

    ProductAvailabilitySearchRepositoryInternalImpl(
        ElasticsearchRestTemplate elasticsearchTemplate,
        ProductAvailabilityRepository repository
    ) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<ProductAvailability> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<ProductAvailability> search(Query query) {
        SearchHits<ProductAvailability> searchHits = elasticsearchTemplate.search(query, ProductAvailability.class);
        List<ProductAvailability> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(ProductAvailability entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
