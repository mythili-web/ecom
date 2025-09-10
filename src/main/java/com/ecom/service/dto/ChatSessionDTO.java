package com.ecom.service.dto;

import com.ecom.domain.enumeration.ChatSource;
import com.ecom.domain.enumeration.ChatStatus;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ChatSession} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChatSessionDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String sessionId;

    @NotNull
    private ChatStatus sessionStatus;

    @NotNull
    private Instant startTime;

    private Instant endTime;

    @Min(value = 0)
    private Integer waitTime;

    @Min(value = 0)
    private Integer responseTime;

    @Min(value = 1)
    @Max(value = 5)
    private Integer customerSatisfactionRating;

    @Size(max = 20000)
    private String chatTranscript;

    private String tags;

    @Min(value = 0)
    private Integer transferCount;

    @Size(max = 500)
    private String transferReason;

    @NotNull
    private Boolean isProactive;

    @NotNull
    private ChatSource source;

    @Size(max = 45)
    private String ipAddress;

    @Size(max = 500)
    private String userAgent;

    @Size(max = 1000)
    private String referrerUrl;

    private Long geoLocationId;

    @Size(max = 10)
    private String language;

    @NotNull
    private Boolean isActive;

    @NotNull
    private Instant createdDate;

    private Instant updatedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private UserProfileDTO customer;

    private SupportAgentDTO agent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public ChatStatus getSessionStatus() {
        return sessionStatus;
    }

    public void setSessionStatus(ChatStatus sessionStatus) {
        this.sessionStatus = sessionStatus;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public Integer getWaitTime() {
        return waitTime;
    }

    public void setWaitTime(Integer waitTime) {
        this.waitTime = waitTime;
    }

    public Integer getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Integer responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(Integer customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public String getChatTranscript() {
        return chatTranscript;
    }

    public void setChatTranscript(String chatTranscript) {
        this.chatTranscript = chatTranscript;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Integer getTransferCount() {
        return transferCount;
    }

    public void setTransferCount(Integer transferCount) {
        this.transferCount = transferCount;
    }

    public String getTransferReason() {
        return transferReason;
    }

    public void setTransferReason(String transferReason) {
        this.transferReason = transferReason;
    }

    public Boolean getIsProactive() {
        return isProactive;
    }

    public void setIsProactive(Boolean isProactive) {
        this.isProactive = isProactive;
    }

    public ChatSource getSource() {
        return source;
    }

    public void setSource(ChatSource source) {
        this.source = source;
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

    public String getReferrerUrl() {
        return referrerUrl;
    }

    public void setReferrerUrl(String referrerUrl) {
        this.referrerUrl = referrerUrl;
    }

    public Long getGeoLocationId() {
        return geoLocationId;
    }

    public void setGeoLocationId(Long geoLocationId) {
        this.geoLocationId = geoLocationId;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserDTO getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(UserDTO modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public UserProfileDTO getCustomer() {
        return customer;
    }

    public void setCustomer(UserProfileDTO customer) {
        this.customer = customer;
    }

    public SupportAgentDTO getAgent() {
        return agent;
    }

    public void setAgent(SupportAgentDTO agent) {
        this.agent = agent;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChatSessionDTO)) {
            return false;
        }

        ChatSessionDTO chatSessionDTO = (ChatSessionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, chatSessionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChatSessionDTO{" +
            "id=" + getId() +
            ", sessionId='" + getSessionId() + "'" +
            ", sessionStatus='" + getSessionStatus() + "'" +
            ", startTime='" + getStartTime() + "'" +
            ", endTime='" + getEndTime() + "'" +
            ", waitTime=" + getWaitTime() +
            ", responseTime=" + getResponseTime() +
            ", customerSatisfactionRating=" + getCustomerSatisfactionRating() +
            ", chatTranscript='" + getChatTranscript() + "'" +
            ", tags='" + getTags() + "'" +
            ", transferCount=" + getTransferCount() +
            ", transferReason='" + getTransferReason() + "'" +
            ", isProactive='" + getIsProactive() + "'" +
            ", source='" + getSource() + "'" +
            ", ipAddress='" + getIpAddress() + "'" +
            ", userAgent='" + getUserAgent() + "'" +
            ", referrerUrl='" + getReferrerUrl() + "'" +
            ", geoLocationId=" + getGeoLocationId() +
            ", language='" + getLanguage() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", updatedDate='" + getUpdatedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", customer=" + getCustomer() +
            ", agent=" + getAgent() +
            "}";
    }
}
