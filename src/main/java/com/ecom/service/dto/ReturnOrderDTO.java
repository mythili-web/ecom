package com.ecom.service.dto;

import com.ecom.domain.enumeration.RefundMethod;
import com.ecom.domain.enumeration.ReturnReason;
import com.ecom.domain.enumeration.ReturnStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.ReturnOrder} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReturnOrderDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String returnNumber;

    @NotNull
    private Instant returnDate;

    @NotNull
    private ReturnReason reason;

    @NotNull
    private ReturnStatus status;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal returnAmount;

    @DecimalMin(value = "0")
    private BigDecimal refundAmount;

    private RefundMethod refundMethod;

    private Instant refundDate;

    private Boolean isPickupRequired;

    private LocalDate pickupDate;

    @Lob
    private String notes;

    private String images;

    @Lob
    private String adminNotes;

    private Instant processedDate;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private OrderDTO order;

    private UserProfileDTO processedByUser;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReturnNumber() {
        return returnNumber;
    }

    public void setReturnNumber(String returnNumber) {
        this.returnNumber = returnNumber;
    }

    public Instant getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Instant returnDate) {
        this.returnDate = returnDate;
    }

    public ReturnReason getReason() {
        return reason;
    }

    public void setReason(ReturnReason reason) {
        this.reason = reason;
    }

    public ReturnStatus getStatus() {
        return status;
    }

    public void setStatus(ReturnStatus status) {
        this.status = status;
    }

    public BigDecimal getReturnAmount() {
        return returnAmount;
    }

    public void setReturnAmount(BigDecimal returnAmount) {
        this.returnAmount = returnAmount;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public RefundMethod getRefundMethod() {
        return refundMethod;
    }

    public void setRefundMethod(RefundMethod refundMethod) {
        this.refundMethod = refundMethod;
    }

    public Instant getRefundDate() {
        return refundDate;
    }

    public void setRefundDate(Instant refundDate) {
        this.refundDate = refundDate;
    }

    public Boolean getIsPickupRequired() {
        return isPickupRequired;
    }

    public void setIsPickupRequired(Boolean isPickupRequired) {
        this.isPickupRequired = isPickupRequired;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(LocalDate pickupDate) {
        this.pickupDate = pickupDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public Instant getProcessedDate() {
        return processedDate;
    }

    public void setProcessedDate(Instant processedDate) {
        this.processedDate = processedDate;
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

    public OrderDTO getOrder() {
        return order;
    }

    public void setOrder(OrderDTO order) {
        this.order = order;
    }

    public UserProfileDTO getProcessedByUser() {
        return processedByUser;
    }

    public void setProcessedByUser(UserProfileDTO processedByUser) {
        this.processedByUser = processedByUser;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReturnOrderDTO)) {
            return false;
        }

        ReturnOrderDTO returnOrderDTO = (ReturnOrderDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, returnOrderDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReturnOrderDTO{" +
            "id=" + getId() +
            ", returnNumber='" + getReturnNumber() + "'" +
            ", returnDate='" + getReturnDate() + "'" +
            ", reason='" + getReason() + "'" +
            ", status='" + getStatus() + "'" +
            ", returnAmount=" + getReturnAmount() +
            ", refundAmount=" + getRefundAmount() +
            ", refundMethod='" + getRefundMethod() + "'" +
            ", refundDate='" + getRefundDate() + "'" +
            ", isPickupRequired='" + getIsPickupRequired() + "'" +
            ", pickupDate='" + getPickupDate() + "'" +
            ", notes='" + getNotes() + "'" +
            ", images='" + getImages() + "'" +
            ", adminNotes='" + getAdminNotes() + "'" +
            ", processedDate='" + getProcessedDate() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", order=" + getOrder() +
            ", processedByUser=" + getProcessedByUser() +
            "}";
    }
}
