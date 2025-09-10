package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.SupportTicket;
import com.ecom.repository.SupportTicketRepository;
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
 * Spring Data Elasticsearch repository for the {@link SupportTicket} entity.
 */
public interface SupportTicketSearchRepository
    extends ElasticsearchRepository<SupportTicket, Long>, SupportTicketSearchRepositoryInternal {}

interface SupportTicketSearchRepositoryInternal {
    Page<SupportTicket> search(String query, Pageable pageable);

    Page<SupportTicket> search(Query query);

    void index(SupportTicket entity);
}

class SupportTicketSearchRepositoryInternalImpl implements SupportTicketSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final SupportTicketRepository repository;

    SupportTicketSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, SupportTicketRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<SupportTicket> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<SupportTicket> search(Query query) {
        SearchHits<SupportTicket> searchHits = elasticsearchTemplate.search(query, SupportTicket.class);
        List<SupportTicket> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(SupportTicket entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
