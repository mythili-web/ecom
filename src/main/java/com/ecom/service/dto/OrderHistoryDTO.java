package com.ecom.service.dto;

import com.ecom.domain.enumeration.EventSource;
import com.ecom.domain.enumeration.OrderEventType;
import com.ecom.domain.enumeration.OrderStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.OrderHistory} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OrderHistoryDTO implements Serializable {

    private Long id;

    @NotNull
    private OrderEventType eventType;

    private OrderStatus previousStatus;

    private OrderStatus newStatus;

    @NotNull
    private Instant eventDate;

    @NotNull
    private EventSource eventSource;

    @NotNull
    @Size(max = 500)
    private String description;

    @Lob
    private String notes;

    private String metadata;

    @Size(max = 45)
    private String ipAddress;

    @Size(max = 500)
    private String userAgent;

    @Size(max = 200)
    private String location;

    @NotNull
    private Boolean isSystemEvent;

    @NotNull
    private Boolean isPublicVisible;

    private Boolean notificationSent;

    @Size(max = 100)
    private String referenceNumber;

    private BigDecimal amount;

    @Size(max = 3)
    private String currency;

    private String attachments;

    private Integer duration;

    @Size(max = 50)
    private String errorCode;

    @Size(max = 500)
    private String errorMessage;

    @Min(value = 0)
    private Integer retryCount;

    private Boolean isReversible;

    private Instant reversedAt;

    @Size(max = 500)
    private String reversalReason;

    private UserDTO eventBy;

    private UserDTO reversedBy;

    private OrderDTO order;
    private Instant createdDate;
    private Instant modifiedDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OrderEventType getEventType() {
        return eventType;
    }

    public void setEventType(OrderEventType eventType) {
        this.eventType = eventType;
    }

    public OrderStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(OrderStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public OrderStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(OrderStatus newStatus) {
        this.newStatus = newStatus;
    }

    public Instant getEventDate() {
        return eventDate;
    }

    public void setEventDate(Instant eventDate) {
        this.eventDate = eventDate;
    }

    public EventSource getEventSource() {
        return eventSource;
    }

    public void setEventSource(EventSource eventSource) {
        this.eventSource = eventSource;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Boolean getIsSystemEvent() {
        return isSystemEvent;
    }

    public void setIsSystemEvent(Boolean isSystemEvent) {
        this.isSystemEvent = isSystemEvent;
    }

    public Boolean getIsPublicVisible() {
        return isPublicVisible;
    }

    public void setIsPublicVisible(Boolean isPublicVisible) {
        this.isPublicVisible = isPublicVisible;
    }

    public Boolean getNotificationSent() {
        return notificationSent;
    }

    public void setNotificationSent(Boolean notificationSent) {
        this.notificationSent = notificationSent;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public Boolean getIsReversible() {
        return isReversible;
    }

    public void setIsReversible(Boolean isReversible) {
        this.isReversible = isReversible;
    }

    public Instant getReversedAt() {
        return reversedAt;
    }

    public void setReversedAt(Instant reversedAt) {
        this.reversedAt = reversedAt;
    }

    public String getReversalReason() {
        return reversalReason;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
    }

    public UserDTO getEventBy() {
        return eventBy;
    }

    public void setEventBy(UserDTO eventBy) {
        this.eventBy = eventBy;
    }

    public UserDTO getReversedBy() {
        return reversedBy;
    }

    public void setReversedBy(UserDTO reversedBy) {
        this.reversedBy = reversedBy;
    }

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderHistoryDTO)) {
            return false;
        }

        OrderHistoryDTO orderHistoryDTO = (OrderHistoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, orderHistoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OrderHistoryDTO{" +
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
            ", eventBy=" + getEventBy() +
            ", reversedBy=" + getReversedBy() +
            ", order=" + getOrder() +
            "}";
    }
}
