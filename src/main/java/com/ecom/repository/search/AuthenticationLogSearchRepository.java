package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.AuthenticationLog;
import com.ecom.repository.AuthenticationLogRepository;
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
 * Spring Data Elasticsearch repository for the {@link AuthenticationLog} entity.
 */
public interface AuthenticationLogSearchRepository
    extends ElasticsearchRepository<AuthenticationLog, Long>, AuthenticationLogSearchRepositoryInternal {}

interface AuthenticationLogSearchRepositoryInternal {
    Page<AuthenticationLog> search(String query, Pageable pageable);

    Page<AuthenticationLog> search(Query query);

    void index(AuthenticationLog entity);
}

class AuthenticationLogSearchRepositoryInternalImpl implements AuthenticationLogSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final AuthenticationLogRepository repository;

    AuthenticationLogSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, AuthenticationLogRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<AuthenticationLog> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<AuthenticationLog> search(Query query) {
        SearchHits<AuthenticationLog> searchHits = elasticsearchTemplate.search(query, AuthenticationLog.class);
        List<AuthenticationLog> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(AuthenticationLog entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
