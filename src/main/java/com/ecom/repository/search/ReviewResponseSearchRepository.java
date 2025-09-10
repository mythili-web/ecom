package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.ReviewResponse;
import com.ecom.repository.ReviewResponseRepository;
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
 * Spring Data Elasticsearch repository for the {@link ReviewResponse} entity.
 */
public interface ReviewResponseSearchRepository
    extends ElasticsearchRepository<ReviewResponse, Long>, ReviewResponseSearchRepositoryInternal {}

interface ReviewResponseSearchRepositoryInternal {
    Page<ReviewResponse> search(String query, Pageable pageable);

    Page<ReviewResponse> search(Query query);

    void index(ReviewResponse entity);
}

class ReviewResponseSearchRepositoryInternalImpl implements ReviewResponseSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final ReviewResponseRepository repository;

    ReviewResponseSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, ReviewResponseRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<ReviewResponse> search(String query, Pageable pageable) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery.setPageable(pageable));
    }

    @Override
    public Page<ReviewResponse> search(Query query) {
        SearchHits<ReviewResponse> searchHits = elasticsearchTemplate.search(query, ReviewResponse.class);
        List<ReviewResponse> hits = searchHits.map(SearchHit::getContent).stream().collect(Collectors.toList());
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(ReviewResponse entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
