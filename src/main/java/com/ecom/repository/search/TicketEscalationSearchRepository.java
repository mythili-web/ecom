package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.TicketEscalation;
import com.ecom.repository.TicketEscalationRepository;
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
 * Spring Data Elasticsearch repository for the {@link TicketEscalation} entity.
 */
public interface TicketEscalationSearchRepository
    extends ElasticsearchRepository<TicketEscalation, Long>, TicketEscalationSearchRepositoryInternal {}

interface TicketEscalationSearchRepositoryInternal {
    Page<TicketEscalation> search(String query, Pageable pageable);

    Page<TicketEscalation> search(Query query);

    void index(TicketEscalation entity);
}

class TicketEscalationSearchRepositoryInternalImpl implements TicketEscalationSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final TicketEscalationRepository repository;

    TicketEscalationSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, TicketEscalationRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<TicketEscalation> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<TicketEscalation> search(Query query) {
        SearchHits<TicketEscalation> searchHits = elasticsearchTemplate.search(query, TicketEscalation.class);
        List<TicketEscalation> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(TicketEscalation entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
