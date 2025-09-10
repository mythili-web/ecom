package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.GiftCardTransaction;
import com.ecom.repository.GiftCardTransactionRepository;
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
 * Spring Data Elasticsearch repository for the {@link GiftCardTransaction} entity.
 */
public interface GiftCardTransactionSearchRepository
    extends ElasticsearchRepository<GiftCardTransaction, Long>, GiftCardTransactionSearchRepositoryInternal {}

interface GiftCardTransactionSearchRepositoryInternal {
    Page<GiftCardTransaction> search(String query, Pageable pageable);

    Page<GiftCardTransaction> search(Query query);

    void index(GiftCardTransaction entity);
}

class GiftCardTransactionSearchRepositoryInternalImpl implements GiftCardTransactionSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final GiftCardTransactionRepository repository;

    GiftCardTransactionSearchRepositoryInternalImpl(
        ElasticsearchRestTemplate elasticsearchTemplate,
        GiftCardTransactionRepository repository
    ) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<GiftCardTransaction> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<GiftCardTransaction> search(Query query) {
        SearchHits<GiftCardTransaction> searchHits = elasticsearchTemplate.search(query, GiftCardTransaction.class);
        List<GiftCardTransaction> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(GiftCardTransaction entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
