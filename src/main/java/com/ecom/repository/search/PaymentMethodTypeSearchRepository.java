package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.PaymentMethodType;
import com.ecom.repository.PaymentMethodTypeRepository;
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
 * Spring Data Elasticsearch repository for the {@link PaymentMethodType} entity.
 */
public interface PaymentMethodTypeSearchRepository
    extends ElasticsearchRepository<PaymentMethodType, Long>, PaymentMethodTypeSearchRepositoryInternal {}

interface PaymentMethodTypeSearchRepositoryInternal {
    Page<PaymentMethodType> search(String query, Pageable pageable);

    Page<PaymentMethodType> search(Query query);

    void index(PaymentMethodType entity);
}

class PaymentMethodTypeSearchRepositoryInternalImpl implements PaymentMethodTypeSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final PaymentMethodTypeRepository repository;

    PaymentMethodTypeSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, PaymentMethodTypeRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<PaymentMethodType> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<PaymentMethodType> search(Query query) {
        SearchHits<PaymentMethodType> searchHits = elasticsearchTemplate.search(query, PaymentMethodType.class);
        List<PaymentMethodType> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(PaymentMethodType entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
