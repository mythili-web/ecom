package com.ecom.domain;

import com.ecom.domain.enumeration.ChatSource;
import com.ecom.domain.enumeration.ChatStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ChatSession.
 */
@Entity
@Table(name = "chat_session")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "chatsession")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChatSession implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 50)
    @Column(name = "session_id", length = 50, nullable = false, unique = true)
    private String sessionId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "session_status", nullable = false)
    private ChatStatus sessionStatus;

    @NotNull
    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time")
    private Instant endTime;

    @Min(value = 0)
    @Column(name = "wait_time")
    private Integer waitTime;

    @Min(value = 0)
    @Column(name = "response_time")
    private Integer responseTime;

    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "customer_satisfaction_rating")
    private Integer customerSatisfactionRating;

    @Size(max = 20000)
    @Column(name = "chat_transcript", length = 20000)
    private String chatTranscript;

    @Column(name = "tags")
    private String tags;

    @Min(value = 0)
    @Column(name = "transfer_count")
    private Integer transferCount;

    @Size(max = 500)
    @Column(name = "transfer_reason", length = 500)
    private String transferReason;

    @NotNull
    @Column(name = "is_proactive", nullable = false)
    private Boolean isProactive;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private ChatSource source;

    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 500)
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Size(max = 1000)
    @Column(name = "referrer_url", length = 1000)
    private String referrerUrl;

    @Column(name = "geo_location_id")
    private Long geoLocationId;

    @Size(max = 10)
    @Column(name = "language", length = 10)
    private String language;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "updated_date")
    private Instant updatedDate;

    @OneToMany(mappedBy = "session")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "sender", "session" }, allowSetters = true)
    private Set<ChatMessage> messages = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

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
    private UserProfile customer;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "user", "assignedTickets", "agentMetrics", "chatSessions", "createdBy", "modifiedBy", "team", "team" },
        allowSetters = true
    )
    private SupportAgent agent;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ChatSession id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSessionId() {
        return this.sessionId;
    }

    public ChatSession sessionId(String sessionId) {
        this.setSessionId(sessionId);
        return this;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public ChatStatus getSessionStatus() {
        return this.sessionStatus;
    }

    public ChatSession sessionStatus(ChatStatus sessionStatus) {
        this.setSessionStatus(sessionStatus);
        return this;
    }

    public void setSessionStatus(ChatStatus sessionStatus) {
        this.sessionStatus = sessionStatus;
    }

    public Instant getStartTime() {
        return this.startTime;
    }

    public ChatSession startTime(Instant startTime) {
        this.setStartTime(startTime);
        return this;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return this.endTime;
    }

    public ChatSession endTime(Instant endTime) {
        this.setEndTime(endTime);
        return this;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public Integer getWaitTime() {
        return this.waitTime;
    }

    public ChatSession waitTime(Integer waitTime) {
        this.setWaitTime(waitTime);
        return this;
    }

    public void setWaitTime(Integer waitTime) {
        this.waitTime = waitTime;
    }

    public Integer getResponseTime() {
        return this.responseTime;
    }

    public ChatSession responseTime(Integer responseTime) {
        this.setResponseTime(responseTime);
        return this;
    }

    public void setResponseTime(Integer responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getCustomerSatisfactionRating() {
        return this.customerSatisfactionRating;
    }

    public ChatSession customerSatisfactionRating(Integer customerSatisfactionRating) {
        this.setCustomerSatisfactionRating(customerSatisfactionRating);
        return this;
    }

    public void setCustomerSatisfactionRating(Integer customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public String getChatTranscript() {
        return this.chatTranscript;
    }

    public ChatSession chatTranscript(String chatTranscript) {
        this.setChatTranscript(chatTranscript);
        return this;
    }

    public void setChatTranscript(String chatTranscript) {
        this.chatTranscript = chatTranscript;
    }

    public String getTags() {
        return this.tags;
    }

    public ChatSession tags(String tags) {
        this.setTags(tags);
        return this;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Integer getTransferCount() {
        return this.transferCount;
    }

    public ChatSession transferCount(Integer transferCount) {
        this.setTransferCount(transferCount);
        return this;
    }

    public void setTransferCount(Integer transferCount) {
        this.transferCount = transferCount;
    }

    public String getTransferReason() {
        return this.transferReason;
    }

    public ChatSession transferReason(String transferReason) {
        this.setTransferReason(transferReason);
        return this;
    }

    public void setTransferReason(String transferReason) {
        this.transferReason = transferReason;
    }

    public Boolean getIsProactive() {
        return this.isProactive;
    }

    public ChatSession isProactive(Boolean isProactive) {
        this.setIsProactive(isProactive);
        return this;
    }

    public void setIsProactive(Boolean isProactive) {
        this.isProactive = isProactive;
    }

    public ChatSource getSource() {
        return this.source;
    }

    public ChatSession source(ChatSource source) {
        this.setSource(source);
        return this;
    }

    public void setSource(ChatSource source) {
        this.source = source;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public ChatSession ipAddress(String ipAddress) {
        this.setIpAddress(ipAddress);
        return this;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public ChatSession userAgent(String userAgent) {
        this.setUserAgent(userAgent);
        return this;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getReferrerUrl() {
        return this.referrerUrl;
    }

    public ChatSession referrerUrl(String referrerUrl) {
        this.setReferrerUrl(referrerUrl);
        return this;
    }

    public void setReferrerUrl(String referrerUrl) {
        this.referrerUrl = referrerUrl;
    }

    public Long getGeoLocationId() {
        return this.geoLocationId;
    }

    public ChatSession geoLocationId(Long geoLocationId) {
        this.setGeoLocationId(geoLocationId);
        return this;
    }

    public void setGeoLocationId(Long geoLocationId) {
        this.geoLocationId = geoLocationId;
    }

    public String getLanguage() {
        return this.language;
    }

    public ChatSession language(String language) {
        this.setLanguage(language);
        return this;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public ChatSession isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public ChatSession createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return this.updatedDate;
    }

    public ChatSession updatedDate(Instant updatedDate) {
        this.setUpdatedDate(updatedDate);
        return this;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Set<ChatMessage> getMessages() {
        return this.messages;
    }

    public void setMessages(Set<ChatMessage> chatMessages) {
        if (this.messages != null) {
            this.messages.forEach(i -> i.setSession(null));
        }
        if (chatMessages != null) {
            chatMessages.forEach(i -> i.setSession(this));
        }
        this.messages = chatMessages;
    }

    public ChatSession messages(Set<ChatMessage> chatMessages) {
        this.setMessages(chatMessages);
        return this;
    }

    public ChatSession addMessages(ChatMessage chatMessage) {
        this.messages.add(chatMessage);
        chatMessage.setSession(this);
        return this;
    }

    public ChatSession removeMessages(ChatMessage chatMessage) {
        this.messages.remove(chatMessage);
        chatMessage.setSession(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ChatSession createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ChatSession modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public UserProfile getCustomer() {
        return this.customer;
    }

    public void setCustomer(UserProfile userProfile) {
        this.customer = userProfile;
    }

    public ChatSession customer(UserProfile userProfile) {
        this.setCustomer(userProfile);
        return this;
    }

    public SupportAgent getAgent() {
        return this.agent;
    }

    public void setAgent(SupportAgent supportAgent) {
        this.agent = supportAgent;
    }

    public ChatSession agent(SupportAgent supportAgent) {
        this.setAgent(supportAgent);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChatSession)) {
            return false;
        }
        return id != null && id.equals(((ChatSession) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChatSession{" +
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
            "}";
    }
}
