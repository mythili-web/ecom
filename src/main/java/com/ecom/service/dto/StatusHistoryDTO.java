package com.ecom.service.dto;

import com.ecom.domain.enumeration.EntityType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.persistence.Lob;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.StatusHistory} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StatusHistoryDTO implements Serializable {

    private Long id;

    @NotNull
    private EntityType entityType;

    @Size(max = 50)
    private String previousStatus;

    @NotNull
    @Size(max = 50)
    private String newStatus;

    @NotNull
    private Instant changedAt;

    @Size(max = 500)
    private String reason;

    @Lob
    private String notes;

    @NotNull
    private Instant createdDate;

    private Instant modifiedDate;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private OrderDTO order;

    private ProductDTO product;

    private UserProfileDTO user;

    private VendorDTO vendor;

    private PaymentDTO payment;

    private ReturnOrderDTO returnOrder;

    private CategoryDTO category;

    private RegionalInventoryDTO regionalInventory;

    private CartDTO cart;

    private WishlistDTO wishlist;

    private UserDTO changedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Instant changedAt) {
        this.changedAt = changedAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    public UserProfileDTO getUser() {
        return user;
    }

    public void setUser(UserProfileDTO user) {
        this.user = user;
    }

    public VendorDTO getVendor() {
        return vendor;
    }

    public void setVendor(VendorDTO vendor) {
        this.vendor = vendor;
    }

    public PaymentDTO getPayment() {
        return payment;
    }

    public void setPayment(PaymentDTO payment) {
        this.payment = payment;
    }

    public ReturnOrderDTO getReturnOrder() {
        return returnOrder;
    }

    public void setReturnOrder(ReturnOrderDTO returnOrder) {
        this.returnOrder = returnOrder;
    }

    public CategoryDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryDTO category) {
        this.category = category;
    }

    public RegionalInventoryDTO getRegionalInventory() {
        return regionalInventory;
    }

    public void setRegionalInventory(RegionalInventoryDTO regionalInventory) {
        this.regionalInventory = regionalInventory;
    }

    public CartDTO getCart() {
        return cart;
    }

    public void setCart(CartDTO cart) {
        this.cart = cart;
    }

    public WishlistDTO getWishlist() {
        return wishlist;
    }

    public void setWishlist(WishlistDTO wishlist) {
        this.wishlist = wishlist;
    }

    public UserDTO getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(UserDTO changedBy) {
        this.changedBy = changedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StatusHistoryDTO)) {
            return false;
        }

        StatusHistoryDTO statusHistoryDTO = (StatusHistoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, statusHistoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StatusHistoryDTO{" +
            "id=" + getId() +
            ", entityType='" + getEntityType() + "'" +
            ", previousStatus='" + getPreviousStatus() + "'" +
            ", newStatus='" + getNewStatus() + "'" +
            ", changedAt='" + getChangedAt() + "'" +
            ", reason='" + getReason() + "'" +
            ", notes='" + getNotes() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", order=" + getOrder() +
            ", product=" + getProduct() +
            ", user=" + getUser() +
            ", vendor=" + getVendor() +
            ", payment=" + getPayment() +
            ", returnOrder=" + getReturnOrder() +
            ", category=" + getCategory() +
            ", regionalInventory=" + getRegionalInventory() +
            ", cart=" + getCart() +
            ", wishlist=" + getWishlist() +
            ", changedBy=" + getChangedBy() +
            "}";
    }
}
