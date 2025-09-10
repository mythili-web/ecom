package com.ecom.service.criteria;

import com.ecom.domain.enumeration.ChatSource;
import com.ecom.domain.enumeration.ChatStatus;
import java.io.Serializable;
import java.util.Objects;
import org.springdoc.api.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.ecom.domain.ChatSession} entity. This class is used
 * in {@link com.ecom.web.rest.ChatSessionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /chat-sessions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChatSessionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ChatStatus
     */
    public static class ChatStatusFilter extends Filter<ChatStatus> {

        public ChatStatusFilter() {}

        public ChatStatusFilter(ChatStatusFilter filter) {
            super(filter);
        }

        @Override
        public ChatStatusFilter copy() {
            return new ChatStatusFilter(this);
        }
    }

    /**
     * Class for filtering ChatSource
     */
    public static class ChatSourceFilter extends Filter<ChatSource> {

        public ChatSourceFilter() {}

        public ChatSourceFilter(ChatSourceFilter filter) {
            super(filter);
        }

        @Override
        public ChatSourceFilter copy() {
            return new ChatSourceFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter sessionId;

    private ChatStatusFilter sessionStatus;

    private InstantFilter startTime;

    private InstantFilter endTime;

    private IntegerFilter waitTime;

    private IntegerFilter responseTime;

    private IntegerFilter customerSatisfactionRating;

    private StringFilter chatTranscript;

    private StringFilter tags;

    private IntegerFilter transferCount;

    private StringFilter transferReason;

    private BooleanFilter isProactive;

    private ChatSourceFilter source;

    private StringFilter ipAddress;

    private StringFilter userAgent;

    private StringFilter referrerUrl;

    private LongFilter geoLocationId;

    private StringFilter language;

    private BooleanFilter isActive;

    private InstantFilter createdDate;

    private InstantFilter updatedDate;

    private LongFilter messagesId;

    private LongFilter createdById;

    private LongFilter modifiedById;

    private LongFilter customerId;

    private LongFilter agentId;

    private Boolean distinct;

    public ChatSessionCriteria() {}

    public ChatSessionCriteria(ChatSessionCriteria other) {
        this.id = other.id == null ? null : other.id.copy();
        this.sessionId = other.sessionId == null ? null : other.sessionId.copy();
        this.sessionStatus = other.sessionStatus == null ? null : other.sessionStatus.copy();
        this.startTime = other.startTime == null ? null : other.startTime.copy();
        this.endTime = other.endTime == null ? null : other.endTime.copy();
        this.waitTime = other.waitTime == null ? null : other.waitTime.copy();
        this.responseTime = other.responseTime == null ? null : other.responseTime.copy();
        this.customerSatisfactionRating = other.customerSatisfactionRating == null ? null : other.customerSatisfactionRating.copy();
        this.chatTranscript = other.chatTranscript == null ? null : other.chatTranscript.copy();
        this.tags = other.tags == null ? null : other.tags.copy();
        this.transferCount = other.transferCount == null ? null : other.transferCount.copy();
        this.transferReason = other.transferReason == null ? null : other.transferReason.copy();
        this.isProactive = other.isProactive == null ? null : other.isProactive.copy();
        this.source = other.source == null ? null : other.source.copy();
        this.ipAddress = other.ipAddress == null ? null : other.ipAddress.copy();
        this.userAgent = other.userAgent == null ? null : other.userAgent.copy();
        this.referrerUrl = other.referrerUrl == null ? null : other.referrerUrl.copy();
        this.geoLocationId = other.geoLocationId == null ? null : other.geoLocationId.copy();
        this.language = other.language == null ? null : other.language.copy();
        this.isActive = other.isActive == null ? null : other.isActive.copy();
        this.createdDate = other.createdDate == null ? null : other.createdDate.copy();
        this.updatedDate = other.updatedDate == null ? null : other.updatedDate.copy();
        this.messagesId = other.messagesId == null ? null : other.messagesId.copy();
        this.createdById = other.createdById == null ? null : other.createdById.copy();
        this.modifiedById = other.modifiedById == null ? null : other.modifiedById.copy();
        this.customerId = other.customerId == null ? null : other.customerId.copy();
        this.agentId = other.agentId == null ? null : other.agentId.copy();
        this.distinct = other.distinct;
    }

    @Override
    public ChatSessionCriteria copy() {
        return new ChatSessionCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public LongFilter id() {
        if (id == null) {
            id = new LongFilter();
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getSessionId() {
        return sessionId;
    }

    public StringFilter sessionId() {
        if (sessionId == null) {
            sessionId = new StringFilter();
        }
        return sessionId;
    }

    public void setSessionId(StringFilter sessionId) {
        this.sessionId = sessionId;
    }

    public ChatStatusFilter getSessionStatus() {
        return sessionStatus;
    }

    public ChatStatusFilter sessionStatus() {
        if (sessionStatus == null) {
            sessionStatus = new ChatStatusFilter();
        }
        return sessionStatus;
    }

    public void setSessionStatus(ChatStatusFilter sessionStatus) {
        this.sessionStatus = sessionStatus;
    }

    public InstantFilter getStartTime() {
        return startTime;
    }

    public InstantFilter startTime() {
        if (startTime == null) {
            startTime = new InstantFilter();
        }
        return startTime;
    }

    public void setStartTime(InstantFilter startTime) {
        this.startTime = startTime;
    }

    public InstantFilter getEndTime() {
        return endTime;
    }

    public InstantFilter endTime() {
        if (endTime == null) {
            endTime = new InstantFilter();
        }
        return endTime;
    }

    public void setEndTime(InstantFilter endTime) {
        this.endTime = endTime;
    }

    public IntegerFilter getWaitTime() {
        return waitTime;
    }

    public IntegerFilter waitTime() {
        if (waitTime == null) {
            waitTime = new IntegerFilter();
        }
        return waitTime;
    }

    public void setWaitTime(IntegerFilter waitTime) {
        this.waitTime = waitTime;
    }

    public IntegerFilter getResponseTime() {
        return responseTime;
    }

    public IntegerFilter responseTime() {
        if (responseTime == null) {
            responseTime = new IntegerFilter();
        }
        return responseTime;
    }

    public void setResponseTime(IntegerFilter responseTime) {
        this.responseTime = responseTime;
    }

    public IntegerFilter getCustomerSatisfactionRating() {
        return customerSatisfactionRating;
    }

    public IntegerFilter customerSatisfactionRating() {
        if (customerSatisfactionRating == null) {
            customerSatisfactionRating = new IntegerFilter();
        }
        return customerSatisfactionRating;
    }

    public void setCustomerSatisfactionRating(IntegerFilter customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public StringFilter getChatTranscript() {
        return chatTranscript;
    }

    public StringFilter chatTranscript() {
        if (chatTranscript == null) {
            chatTranscript = new StringFilter();
        }
        return chatTranscript;
    }

    public void setChatTranscript(StringFilter chatTranscript) {
        this.chatTranscript = chatTranscript;
    }

    public StringFilter getTags() {
        return tags;
    }

    public StringFilter tags() {
        if (tags == null) {
            tags = new StringFilter();
        }
        return tags;
    }

    public void setTags(StringFilter tags) {
        this.tags = tags;
    }

    public IntegerFilter getTransferCount() {
        return transferCount;
    }

    public IntegerFilter transferCount() {
        if (transferCount == null) {
            transferCount = new IntegerFilter();
        }
        return transferCount;
    }

    public void setTransferCount(IntegerFilter transferCount) {
        this.transferCount = transferCount;
    }

    public StringFilter getTransferReason() {
        return transferReason;
    }

    public StringFilter transferReason() {
        if (transferReason == null) {
            transferReason = new StringFilter();
        }
        return transferReason;
    }

    public void setTransferReason(StringFilter transferReason) {
        this.transferReason = transferReason;
    }

    public BooleanFilter getIsProactive() {
        return isProactive;
    }

    public BooleanFilter isProactive() {
        if (isProactive == null) {
            isProactive = new BooleanFilter();
        }
        return isProactive;
    }

    public void setIsProactive(BooleanFilter isProactive) {
        this.isProactive = isProactive;
    }

    public ChatSourceFilter getSource() {
        return source;
    }

    public ChatSourceFilter source() {
        if (source == null) {
            source = new ChatSourceFilter();
        }
        return source;
    }

    public void setSource(ChatSourceFilter source) {
        this.source = source;
    }

    public StringFilter getIpAddress() {
        return ipAddress;
    }

    public StringFilter ipAddress() {
        if (ipAddress == null) {
            ipAddress = new StringFilter();
        }
        return ipAddress;
    }

    public void setIpAddress(StringFilter ipAddress) {
        this.ipAddress = ipAddress;
    }

    public StringFilter getUserAgent() {
        return userAgent;
    }

    public StringFilter userAgent() {
        if (userAgent == null) {
            userAgent = new StringFilter();
        }
        return userAgent;
    }

    public void setUserAgent(StringFilter userAgent) {
        this.userAgent = userAgent;
    }

    public StringFilter getReferrerUrl() {
        return referrerUrl;
    }

    public StringFilter referrerUrl() {
        if (referrerUrl == null) {
            referrerUrl = new StringFilter();
        }
        return referrerUrl;
    }

    public void setReferrerUrl(StringFilter referrerUrl) {
        this.referrerUrl = referrerUrl;
    }

    public LongFilter getGeoLocationId() {
        return geoLocationId;
    }

    public LongFilter geoLocationId() {
        if (geoLocationId == null) {
            geoLocationId = new LongFilter();
        }
        return geoLocationId;
    }

    public void setGeoLocationId(LongFilter geoLocationId) {
        this.geoLocationId = geoLocationId;
    }

    public StringFilter getLanguage() {
        return language;
    }

    public StringFilter language() {
        if (language == null) {
            language = new StringFilter();
        }
        return language;
    }

    public void setLanguage(StringFilter language) {
        this.language = language;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            isActive = new BooleanFilter();
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public InstantFilter getCreatedDate() {
        return createdDate;
    }

    public InstantFilter createdDate() {
        if (createdDate == null) {
            createdDate = new InstantFilter();
        }
        return createdDate;
    }

    public void setCreatedDate(InstantFilter createdDate) {
        this.createdDate = createdDate;
    }

    public InstantFilter getUpdatedDate() {
        return updatedDate;
    }

    public InstantFilter updatedDate() {
        if (updatedDate == null) {
            updatedDate = new InstantFilter();
        }
        return updatedDate;
    }

    public void setUpdatedDate(InstantFilter updatedDate) {
        this.updatedDate = updatedDate;
    }

    public LongFilter getMessagesId() {
        return messagesId;
    }

    public LongFilter messagesId() {
        if (messagesId == null) {
            messagesId = new LongFilter();
        }
        return messagesId;
    }

    public void setMessagesId(LongFilter messagesId) {
        this.messagesId = messagesId;
    }

    public LongFilter getCreatedById() {
        return createdById;
    }

    public LongFilter createdById() {
        if (createdById == null) {
            createdById = new LongFilter();
        }
        return createdById;
    }

    public void setCreatedById(LongFilter createdById) {
        this.createdById = createdById;
    }

    public LongFilter getModifiedById() {
        return modifiedById;
    }

    public LongFilter modifiedById() {
        if (modifiedById == null) {
            modifiedById = new LongFilter();
        }
        return modifiedById;
    }

    public void setModifiedById(LongFilter modifiedById) {
        this.modifiedById = modifiedById;
    }

    public LongFilter getCustomerId() {
        return customerId;
    }

    public LongFilter customerId() {
        if (customerId == null) {
            customerId = new LongFilter();
        }
        return customerId;
    }

    public void setCustomerId(LongFilter customerId) {
        this.customerId = customerId;
    }

    public LongFilter getAgentId() {
        return agentId;
    }

    public LongFilter agentId() {
        if (agentId == null) {
            agentId = new LongFilter();
        }
        return agentId;
    }

    public void setAgentId(LongFilter agentId) {
        this.agentId = agentId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final ChatSessionCriteria that = (ChatSessionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(sessionId, that.sessionId) &&
            Objects.equals(sessionStatus, that.sessionStatus) &&
            Objects.equals(startTime, that.startTime) &&
            Objects.equals(endTime, that.endTime) &&
            Objects.equals(waitTime, that.waitTime) &&
            Objects.equals(responseTime, that.responseTime) &&
            Objects.equals(customerSatisfactionRating, that.customerSatisfactionRating) &&
            Objects.equals(chatTranscript, that.chatTranscript) &&
            Objects.equals(tags, that.tags) &&
            Objects.equals(transferCount, that.transferCount) &&
            Objects.equals(transferReason, that.transferReason) &&
            Objects.equals(isProactive, that.isProactive) &&
            Objects.equals(source, that.source) &&
            Objects.equals(ipAddress, that.ipAddress) &&
            Objects.equals(userAgent, that.userAgent) &&
            Objects.equals(referrerUrl, that.referrerUrl) &&
            Objects.equals(geoLocationId, that.geoLocationId) &&
            Objects.equals(language, that.language) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(createdDate, that.createdDate) &&
            Objects.equals(updatedDate, that.updatedDate) &&
            Objects.equals(messagesId, that.messagesId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(modifiedById, that.modifiedById) &&
            Objects.equals(customerId, that.customerId) &&
            Objects.equals(agentId, that.agentId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            sessionId,
            sessionStatus,
            startTime,
            endTime,
            waitTime,
            responseTime,
            customerSatisfactionRating,
            chatTranscript,
            tags,
            transferCount,
            transferReason,
            isProactive,
            source,
            ipAddress,
            userAgent,
            referrerUrl,
            geoLocationId,
            language,
            isActive,
            createdDate,
            updatedDate,
            messagesId,
            createdById,
            modifiedById,
            customerId,
            agentId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChatSessionCriteria{" +
            (id != null ? "id=" + id + ", " : "") +
            (sessionId != null ? "sessionId=" + sessionId + ", " : "") +
            (sessionStatus != null ? "sessionStatus=" + sessionStatus + ", " : "") +
            (startTime != null ? "startTime=" + startTime + ", " : "") +
            (endTime != null ? "endTime=" + endTime + ", " : "") +
            (waitTime != null ? "waitTime=" + waitTime + ", " : "") +
            (responseTime != null ? "responseTime=" + responseTime + ", " : "") +
            (customerSatisfactionRating != null ? "customerSatisfactionRating=" + customerSatisfactionRating + ", " : "") +
            (chatTranscript != null ? "chatTranscript=" + chatTranscript + ", " : "") +
            (tags != null ? "tags=" + tags + ", " : "") +
            (transferCount != null ? "transferCount=" + transferCount + ", " : "") +
            (transferReason != null ? "transferReason=" + transferReason + ", " : "") +
            (isProactive != null ? "isProactive=" + isProactive + ", " : "") +
            (source != null ? "source=" + source + ", " : "") +
            (ipAddress != null ? "ipAddress=" + ipAddress + ", " : "") +
            (userAgent != null ? "userAgent=" + userAgent + ", " : "") +
            (referrerUrl != null ? "referrerUrl=" + referrerUrl + ", " : "") +
            (geoLocationId != null ? "geoLocationId=" + geoLocationId + ", " : "") +
            (language != null ? "language=" + language + ", " : "") +
            (isActive != null ? "isActive=" + isActive + ", " : "") +
            (createdDate != null ? "createdDate=" + createdDate + ", " : "") +
            (updatedDate != null ? "updatedDate=" + updatedDate + ", " : "") +
            (messagesId != null ? "messagesId=" + messagesId + ", " : "") +
            (createdById != null ? "createdById=" + createdById + ", " : "") +
            (modifiedById != null ? "modifiedById=" + modifiedById + ", " : "") +
            (customerId != null ? "customerId=" + customerId + ", " : "") +
            (agentId != null ? "agentId=" + agentId + ", " : "") +
            (distinct != null ? "distinct=" + distinct + ", " : "") +
            "}";
    }
}
