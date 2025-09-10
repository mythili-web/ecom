package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.TicketMessage;
import com.ecom.repository.TicketMessageRepository;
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
 * Spring Data Elasticsearch repository for the {@link TicketMessage} entity.
 */
public interface TicketMessageSearchRepository
    extends ElasticsearchRepository<TicketMessage, Long>, TicketMessageSearchRepositoryInternal {}

interface TicketMessageSearchRepositoryInternal {
    Page<TicketMessage> search(String query, Pageable pageable);

    Page<TicketMessage> search(Query query);

    void index(TicketMessage entity);
}

class TicketMessageSearchRepositoryInternalImpl implements TicketMessageSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final TicketMessageRepository repository;

    TicketMessageSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, TicketMessageRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<TicketMessage> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<TicketMessage> search(Query query) {
        SearchHits<TicketMessage> searchHits = elasticsearchTemplate.search(query, TicketMessage.class);
        List<TicketMessage> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(TicketMessage entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
