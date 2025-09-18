package com.ecom.domain;

import com.ecom.domain.enumeration.EventSource;
import com.ecom.domain.enumeration.OrderEventType;
import com.ecom.domain.enumeration.OrderStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A OrderHistory.
 */
@Entity
@Table(name = "order_history")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "orderhistory")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private OrderEventType eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private OrderStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private OrderStatus newStatus;

    @NotNull
    @Column(name = "event_date", nullable = false)
    private Instant eventDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "event_source", nullable = false)
    private EventSource eventSource;

    @NotNull
    @Size(max = 500)
    @Column(name = "description", length = 500, nullable = false)
    private String description;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "notes")
    private String notes;

    @Column(name = "metadata")
    private String metadata;

    @Size(max = 45)
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 500)
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Size(max = 200)
    @Column(name = "location", length = 200)
    private String location;

    @NotNull
    @Column(name = "is_system_event", nullable = false)
    private Boolean isSystemEvent;

    @NotNull
    @Column(name = "is_public_visible", nullable = false)
    private Boolean isPublicVisible;

    @Column(name = "notification_sent")
    private Boolean notificationSent;

    @Size(max = 100)
    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @Column(name = "amount", precision = 21, scale = 2)
    private BigDecimal amount;

    @Size(max = 3)
    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "attachments")
    private String attachments;

    @Column(name = "duration")
    private Integer duration;

    @Size(max = 50)
    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Size(max = 500)
    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Min(value = 0)
    @Column(name = "retry_count")
    private Integer retryCount;

    @Column(name = "is_reversible")
    private Boolean isReversible;

    @Column(name = "reversed_at")
    private Instant reversedAt;

    @Size(max = 500)
    @Column(name = "reversal_reason", length = 500)
    private String reversalReason;

    @ManyToOne
    private User eventBy;

    @ManyToOne
    private User reversedBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "items",
            "addresses",
            "payments",
            "returnOrders",
            "adjustments",
            "orderHistories",
            "shipments",
            "deliveryAttempts",
            "supportTickets",
            "customer",
        },
        allowSetters = true
    )
    private Order order;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public OrderHistory id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OrderEventType getEventType() {
        return this.eventType;
    }

    public OrderHistory eventType(OrderEventType eventType) {
        this.setEventType(eventType);
        return this;
    }

    public void setEventType(OrderEventType eventType) {
        this.eventType = eventType;
    }

    public OrderStatus getPreviousStatus() {
        return this.previousStatus;
    }

    public OrderHistory previousStatus(OrderStatus previousStatus) {
        this.setPreviousStatus(previousStatus);
        return this;
    }

    public void setPreviousStatus(OrderStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public OrderStatus getNewStatus() {
        return this.newStatus;
    }

    public OrderHistory newStatus(OrderStatus newStatus) {
        this.setNewStatus(newStatus);
        return this;
    }

    public void setNewStatus(OrderStatus newStatus) {
        this.newStatus = newStatus;
    }

    public Instant getEventDate() {
        return this.eventDate;
    }

    public OrderHistory eventDate(Instant eventDate) {
        this.setEventDate(eventDate);
        return this;
    }

    public void setEventDate(Instant eventDate) {
        this.eventDate = eventDate;
    }

    public EventSource getEventSource() {
        return this.eventSource;
    }

    public OrderHistory eventSource(EventSource eventSource) {
        this.setEventSource(eventSource);
        return this;
    }

    public void setEventSource(EventSource eventSource) {
        this.eventSource = eventSource;
    }

    public String getDescription() {
        return this.description;
    }

    public OrderHistory description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNotes() {
        return this.notes;
    }

    public OrderHistory notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getMetadata() {
        return this.metadata;
    }

    public OrderHistory metadata(String metadata) {
        this.setMetadata(metadata);
        return this;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public OrderHistory ipAddress(String ipAddress) {
        this.setIpAddress(ipAddress);
        return this;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return this.userAgent;
    }

    public OrderHistory userAgent(String userAgent) {
        this.setUserAgent(userAgent);
        return this;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getLocation() {
        return this.location;
    }

    public OrderHistory location(String location) {
        this.setLocation(location);
        return this;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Boolean getIsSystemEvent() {
        return this.isSystemEvent;
    }

    public OrderHistory isSystemEvent(Boolean isSystemEvent) {
        this.setIsSystemEvent(isSystemEvent);
        return this;
    }

    public void setIsSystemEvent(Boolean isSystemEvent) {
        this.isSystemEvent = isSystemEvent;
    }

    public Boolean getIsPublicVisible() {
        return this.isPublicVisible;
    }

    public OrderHistory isPublicVisible(Boolean isPublicVisible) {
        this.setIsPublicVisible(isPublicVisible);
        return this;
    }

    public void setIsPublicVisible(Boolean isPublicVisible) {
        this.isPublicVisible = isPublicVisible;
    }

    public Boolean getNotificationSent() {
        return this.notificationSent;
    }

    public OrderHistory notificationSent(Boolean notificationSent) {
        this.setNotificationSent(notificationSent);
        return this;
    }

    public void setNotificationSent(Boolean notificationSent) {
        this.notificationSent = notificationSent;
    }

    public String getReferenceNumber() {
        return this.referenceNumber;
    }

    public OrderHistory referenceNumber(String referenceNumber) {
        this.setReferenceNumber(referenceNumber);
        return this;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public OrderHistory amount(BigDecimal amount) {
        this.setAmount(amount);
        return this;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return this.currency;
    }

    public OrderHistory currency(String currency) {
        this.setCurrency(currency);
        return this;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public OrderHistory attachments(String attachments) {
        this.setAttachments(attachments);
        return this;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Integer getDuration() {
        return this.duration;
    }

    public OrderHistory duration(Integer duration) {
        this.setDuration(duration);
        return this;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getErrorCode() {
        return this.errorCode;
    }

    public OrderHistory errorCode(String errorCode) {
        this.setErrorCode(errorCode);
        return this;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public OrderHistory errorMessage(String errorMessage) {
        this.setErrorMessage(errorMessage);
        return this;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Integer getRetryCount() {
        return this.retryCount;
    }

    public OrderHistory retryCount(Integer retryCount) {
        this.setRetryCount(retryCount);
        return this;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public Boolean getIsReversible() {
        return this.isReversible;
    }

    public OrderHistory isReversible(Boolean isReversible) {
        this.setIsReversible(isReversible);
        return this;
    }

    public void setIsReversible(Boolean isReversible) {
        this.isReversible = isReversible;
    }

    public Instant getReversedAt() {
        return this.reversedAt;
    }

    public OrderHistory reversedAt(Instant reversedAt) {
        this.setReversedAt(reversedAt);
        return this;
    }

    public void setReversedAt(Instant reversedAt) {
        this.reversedAt = reversedAt;
    }

    public String getReversalReason() {
        return this.reversalReason;
    }

    public OrderHistory reversalReason(String reversalReason) {
        this.setReversalReason(reversalReason);
        return this;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
    }

    public User getEventBy() {
        return this.eventBy;
    }

    public void setEventBy(User user) {
        this.eventBy = user;
    }

    public OrderHistory eventBy(User user) {
        this.setEventBy(user);
        return this;
    }

    public User getReversedBy() {
        return this.reversedBy;
    }

    public void setReversedBy(User user) {
        this.reversedBy = user;
    }

    public OrderHistory reversedBy(User user) {
        this.setReversedBy(user);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public OrderHistory order(Order order) {
        this.setOrder(order);
        return this;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public OrderHistory createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public OrderHistory modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderHistory)) {
            return false;
        }
        return id != null && id.equals(((OrderHistory) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderHistory{" +
            "id=" + getId() +
            ", eventType='" + getEventType() + "'" +
            ", previousStatus='" + getPreviousStatus() + "'" +
            ", newStatus='" + getNewStatus() + "'" +
            ", eventDate='" + getEventDate() + "'" +
            ", eventSource='" + getEventSource() + "'" +
            ", description='" + getDescription() + "'" +
            ", notes='" + getNotes() + "'" +
            ", metadata='" + getMetadata() + "'" +
            ", ipAddress='" + getIpAddress() + "'" +
            ", userAgent='" + getUserAgent() + "'" +
            ", location='" + getLocation() + "'" +
            ", isSystemEvent='" + getIsSystemEvent() + "'" +
            ", isPublicVisible='" + getIsPublicVisible() + "'" +
            ", notificationSent='" + getNotificationSent() + "'" +
            ", referenceNumber='" + getReferenceNumber() + "'" +
            ", amount=" + getAmount() +
            ", currency='" + getCurrency() + "'" +
            ", attachments='" + getAttachments() + "'" +
            ", duration=" + getDuration() +
            ", errorCode='" + getErrorCode() + "'" +
            ", errorMessage='" + getErrorMessage() + "'" +
            ", retryCount=" + getRetryCount() +
            ", isReversible='" + getIsReversible() + "'" +
            ", reversedAt='" + getReversedAt() + "'" +
            ", reversalReason='" + getReversalReason() + "'" +
            "}";
    }
}
