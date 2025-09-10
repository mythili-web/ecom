package com.ecom.service.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.SearchQuery} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SearchQueryDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 500)
    private String query;

    @Min(value = 0)
    private Integer results;

    @Min(value = 0)
    private Integer clickthrough;

    @NotNull
    private Instant searchDate;

    @Size(max = 100)
    private String sessionId;

    private String filters;

    @Size(max = 50)
    private String sortBy;

    @Min(value = 1)
    private Integer pageNumber;

    @Size(max = 45)
    private String ipAddress;

    @Size(max = 500)
    private String userAgent;

    private UserProfileDTO user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Integer getResults() {
        return results;
    }

    public void setResults(Integer results) {
        this.results = results;
    }

    public Integer getClickthrough() {
        return clickthrough;
    }

    public void setClickthrough(Integer clickthrough) {
        this.clickthrough = clickthrough;
    }

    public Instant getSearchDate() {
        return searchDate;
    }

    public void setSearchDate(Instant searchDate) {
        this.searchDate = searchDate;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getFilters() {
        return filters;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public Integer getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SearchQueryDTO)) {
            return false;
        }

        SearchQueryDTO searchQueryDTO = (SearchQueryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, searchQueryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SearchQueryDTO{" +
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
            ", user=" + getUser() +
            "}";
    }
}
