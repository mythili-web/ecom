package com.ecom.domain;

import com.ecom.domain.enumeration.EntityType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;

/**
 * A StatusHistory.
 */
@Entity
@Table(name = "status_history")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "statushistory")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class StatusHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false)
    private EntityType entityType;

    @Size(max = 50)
    @Column(name = "previous_status", length = 50)
    private String previousStatus;

    @NotNull
    @Size(max = 50)
    @Column(name = "new_status", length = 50, nullable = false)
    private String newStatus;

    @NotNull
    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @Size(max = 500)
    @Column(name = "reason", length = 500)
    private String reason;

    @Lob
    @Type(type = "org.hibernate.type.TextType")
    @Column(name = "notes")
    private String notes;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "modified_date")
    private Instant modifiedDate;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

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

    @ManyToOne
    @JsonIgnoreProperties(
        value = {
            "media",
            "variants",
            "attributes",
            "inventories",
            "prices",
            "availabilities",
            "regionalInventories",
            "reviews",
            "cartItems",
            "wishlistItems",
            "supportTickets",
            "createdBy",
            "modifiedBy",
            "category",
            "vendor",
        },
        allowSetters = true
    )
    private Product product;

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

    @ManyToOne
    @JsonIgnoreProperties(value = { "products", "addresses", "notifications" }, allowSetters = true)
    private Vendor vendor;

    @ManyToOne
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "order", "gateway", "paymentMethodType" }, allowSetters = true)
    private Payment payment;

    @ManyToOne
    @JsonIgnoreProperties(value = { "items", "createdBy", "modifiedBy", "order", "processedByUser" }, allowSetters = true)
    private ReturnOrder returnOrder;

    @ManyToOne
    @JsonIgnoreProperties(value = { "children", "products", "createdBy", "modifiedBy", "parent" }, allowSetters = true)
    private Category category;

    @ManyToOne
    @JsonIgnoreProperties(value = { "movements", "createdBy", "modifiedBy", "product" }, allowSetters = true)
    private RegionalInventory regionalInventory;

    @ManyToOne
    @JsonIgnoreProperties(value = { "items", "user" }, allowSetters = true)
    private Cart cart;

    @ManyToOne
    @JsonIgnoreProperties(value = { "items", "user" }, allowSetters = true)
    private Wishlist wishlist;

    @ManyToOne
    private User changedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public StatusHistory id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EntityType getEntityType() {
        return this.entityType;
    }

    public StatusHistory entityType(EntityType entityType) {
        this.setEntityType(entityType);
        return this;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public String getPreviousStatus() {
        return this.previousStatus;
    }

    public StatusHistory previousStatus(String previousStatus) {
        this.setPreviousStatus(previousStatus);
        return this;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return this.newStatus;
    }

    public StatusHistory newStatus(String newStatus) {
        this.setNewStatus(newStatus);
        return this;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public Instant getChangedAt() {
        return this.changedAt;
    }

    public StatusHistory changedAt(Instant changedAt) {
        this.setChangedAt(changedAt);
        return this;
    }

    public void setChangedAt(Instant changedAt) {
        this.changedAt = changedAt;
    }

    public String getReason() {
        return this.reason;
    }

    public StatusHistory reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getNotes() {
        return this.notes;
    }

    public StatusHistory notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public StatusHistory createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public StatusHistory modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public StatusHistory createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public StatusHistory modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public StatusHistory order(Order order) {
        this.setOrder(order);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public StatusHistory product(Product product) {
        this.setProduct(product);
        return this;
    }

    public UserProfile getUser() {
        return this.user;
    }

    public void setUser(UserProfile userProfile) {
        this.user = userProfile;
    }

    public StatusHistory user(UserProfile userProfile) {
        this.setUser(userProfile);
        return this;
    }

    public Vendor getVendor() {
        return this.vendor;
    }

    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }

    public StatusHistory vendor(Vendor vendor) {
        this.setVendor(vendor);
        return this;
    }

    public Payment getPayment() {
        return this.payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public StatusHistory payment(Payment payment) {
        this.setPayment(payment);
        return this;
    }

    public ReturnOrder getReturnOrder() {
        return this.returnOrder;
    }

    public void setReturnOrder(ReturnOrder returnOrder) {
        this.returnOrder = returnOrder;
    }

    public StatusHistory returnOrder(ReturnOrder returnOrder) {
        this.setReturnOrder(returnOrder);
        return this;
    }

    public Category getCategory() {
        return this.category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public StatusHistory category(Category category) {
        this.setCategory(category);
        return this;
    }

    public RegionalInventory getRegionalInventory() {
        return this.regionalInventory;
    }

    public void setRegionalInventory(RegionalInventory regionalInventory) {
        this.regionalInventory = regionalInventory;
    }

    public StatusHistory regionalInventory(RegionalInventory regionalInventory) {
        this.setRegionalInventory(regionalInventory);
        return this;
    }

    public Cart getCart() {
        return this.cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public StatusHistory cart(Cart cart) {
        this.setCart(cart);
        return this;
    }

    public Wishlist getWishlist() {
        return this.wishlist;
    }

    public void setWishlist(Wishlist wishlist) {
        this.wishlist = wishlist;
    }

    public StatusHistory wishlist(Wishlist wishlist) {
        this.setWishlist(wishlist);
        return this;
    }

    public User getChangedBy() {
        return this.changedBy;
    }

    public void setChangedBy(User user) {
        this.changedBy = user;
    }

    public StatusHistory changedBy(User user) {
        this.setChangedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StatusHistory)) {
            return false;
        }
        return id != null && id.equals(((StatusHistory) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "StatusHistory{" +
            "id=" + getId() +
            ", entityType='" + getEntityType() + "'" +
            ", previousStatus='" + getPreviousStatus() + "'" +
            ", newStatus='" + getNewStatus() + "'" +
            ", changedAt='" + getChangedAt() + "'" +
            ", reason='" + getReason() + "'" +
            ", notes='" + getNotes() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
