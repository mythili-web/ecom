package com.ecom.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A SearchQuery.
 */
@Entity
@Table(name = "search_query")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "searchquery")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SearchQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 500)
    @Column(name = "query", length = 500, nullable = false)
    private String query;

    @Min(value = 0)
    @Column(name = "results")
    private Integer results;

    @Min(value = 0)
    @Column(name = "clickthrough")
    private Integer clickthrough;

    @NotNull
    @Column(name = "search_date", nullable = false)
    private Instant searchDate;

    @Size(max = 100)
    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Column(name = "filters")
    private String filters;

    @Size(max = 50)
    @Column(name = "sort_by", length = 50)
    private String sortBy;

    @Min(value = 1)
    @Column(name = "page_number")
    private Integer pageNumber;

    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 500)
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "user",
            "addresses",
            "userRoles",
            "orders",
            "carts",
            "wishlists",
            "notifications",
            "contactForms",
            "assignedContactForms",
            "processedReturnOrders",
            "searchQueries",
            "otpVerifications",
            "authenticationLogs",
            "purchasedGiftCards",
            "supportTickets",
            "chatSessions",
            "authoredKnowledgeBases",
            "reviewedKnowledgeBases",
            "country",
            "createdBy",
            "modifiedBy",
        },
        allowSetters = true
    )
    private UserProfile user;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SearchQuery id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuery() {
        return this.query;
    }

    public SearchQuery query(String query) {
        this.setQuery(query);
        return this;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Integer getResults() {
        return this.results;
    }

    public SearchQuery results(Integer results) {
        this.setResults(results);
        return this;
    }

    public void setResults(Integer results) {
        this.results = results;
    }

    public Integer getClickthrough() {
        return this.clickthrough;
    }

    public SearchQuery clickthrough(Integer clickthrough) {
        this.setClickthrough(clickthrough);
        return this;
    }

    public void setClickthrough(Integer clickthrough) {
        this.clickthrough = clickthrough;
    }

    public Instant getSearchDate() {
        return this.searchDate;
    }

    public SearchQuery searchDate(Instant searchDate) {
        this.setSearchDate(searchDate);
        return this;
    }

    public void setSearchDate(Instant searchDate) {
        this.searchDate = searchDate;
    }

    public String getSessionId() {
        return this.sessionId;
    }

    public SearchQuery sessionId(String sessionId) {
        this.setSessionId(sessionId);
        return this;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getFilters() {
        return this.filters;
    }

    public SearchQuery filters(String filters) {
        this.setFilters(filters);
        return this;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    public String getSortBy() {
        return this.sortBy;
    }

    public SearchQuery sortBy(String sortBy) {
        this.setSortBy(sortBy);
        return this;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public Integer getPageNumber() {
        return this.pageNumber;
    }

    public SearchQuery pageNumber(Integer pageNumber) {
        this.setPageNumber(pageNumber);
        return this;
    }

    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public SearchQuery ipAddress(String ipAddress) {
        this.setIpAddress(ipAddress);
        return this;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public SearchQuery userAgent(String userAgent) {
        this.setUserAgent(userAgent);
        return this;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public SearchQuery user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SearchQuery)) {
            return false;
        }
        return id != null && id.equals(((SearchQuery) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SearchQuery{" +
            "id=" + getId() +
            ", query='" + getQuery() + "'" +
            ", results=" + getResults() +
            ", clickthrough=" + getClickthrough() +
            ", searchDate='" + getSearchDate() + "'" +
            ", sessionId='" + getSessionId() + "'" +
            ", filters='" + getFilters() + "'" +
            ", sortBy='" + getSortBy() + "'" +
            ", pageNumber=" + getPageNumber() +
            ", ipAddress='" + getIpAddress() + "'" +
            ", userAgent='" + getUserAgent() + "'" +
            "}";
    }
}
