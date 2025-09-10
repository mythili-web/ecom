package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.RegionalPaymentMethod;
import com.ecom.repository.RegionalPaymentMethodRepository;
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
 * Spring Data Elasticsearch repository for the {@link RegionalPaymentMethod} entity.
 */
public interface RegionalPaymentMethodSearchRepository
    extends ElasticsearchRepository<RegionalPaymentMethod, Long>, RegionalPaymentMethodSearchRepositoryInternal {}

interface RegionalPaymentMethodSearchRepositoryInternal {
    Page<RegionalPaymentMethod> search(String query, Pageable pageable);

    Page<RegionalPaymentMethod> search(Query query);

    void index(RegionalPaymentMethod entity);
}

class RegionalPaymentMethodSearchRepositoryInternalImpl implements RegionalPaymentMethodSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final RegionalPaymentMethodRepository repository;

    RegionalPaymentMethodSearchRepositoryInternalImpl(
        ElasticsearchRestTemplate elasticsearchTemplate,
        RegionalPaymentMethodRepository repository
    ) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<RegionalPaymentMethod> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<RegionalPaymentMethod> search(Query query) {
        SearchHits<RegionalPaymentMethod> searchHits = elasticsearchTemplate.search(query, RegionalPaymentMethod.class);
        List<RegionalPaymentMethod> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(RegionalPaymentMethod entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
