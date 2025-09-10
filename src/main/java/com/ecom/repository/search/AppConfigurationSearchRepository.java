package com.ecom.repository.search;

import static org.elasticsearch.index.query.QueryBuilders.queryStringQuery;

import com.ecom.domain.AppConfiguration;
import com.ecom.repository.AppConfigurationRepository;
import java.util.stream.Stream;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Data Elasticsearch repository for the {@link AppConfiguration} entity.
 */
public interface AppConfigurationSearchRepository
    extends ElasticsearchRepository<AppConfiguration, Long>, AppConfigurationSearchRepositoryInternal {}

interface AppConfigurationSearchRepositoryInternal {
    Stream<AppConfiguration> search(String query);

    Stream<AppConfiguration> search(Query query);

    void index(AppConfiguration entity);
}

class AppConfigurationSearchRepositoryInternalImpl implements AppConfigurationSearchRepositoryInternal {

    private final ElasticsearchRestTemplate elasticsearchTemplate;
    private final AppConfigurationRepository repository;

    AppConfigurationSearchRepositoryInternalImpl(ElasticsearchRestTemplate elasticsearchTemplate, AppConfigurationRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Stream<AppConfiguration> search(String query) {
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(queryStringQuery(query));
        return search(nativeSearchQuery);
    }

    @Override
    public Stream<AppConfiguration> search(Query query) {
        return elasticsearchTemplate.search(query, AppConfiguration.class).map(SearchHit::getContent).stream();
    }

    @Override
    public void index(AppConfiguration entity) {
        repository.findById(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }
}
