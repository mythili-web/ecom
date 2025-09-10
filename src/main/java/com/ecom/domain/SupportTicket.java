package com.ecom.domain;

import com.ecom.domain.enumeration.SupportCategory;
import com.ecom.domain.enumeration.TicketPriority;
import com.ecom.domain.enumeration.TicketSource;
import com.ecom.domain.enumeration.TicketStatus;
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
 * A SupportTicket.
 */
@Entity
@Table(name = "support_ticket")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "supportticket")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportTicket implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 20)
    @Column(name = "ticket_number", length = 20, nullable = false, unique = true)
    private String ticketNumber;

    @NotNull
    @Size(max = 255)
    @Column(name = "subject", length = 255, nullable = false)
    private String subject;

    @NotNull
    @Size(max = 2000)
    @Column(name = "description", length = 2000, nullable = false)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private TicketPriority priority;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TicketStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private SupportCategory category;

    @Size(max = 100)
    @Column(name = "sub_category", length = 100)
    private String subCategory;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private TicketSource source;

    @Column(name = "estimated_resolution_time")
    private Instant estimatedResolutionTime;

    @Column(name = "actual_resolution_time")
    private Instant actualResolutionTime;

    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "customer_satisfaction_rating")
    private Integer customerSatisfactionRating;

    @Size(max = 1000)
    @Column(name = "customer_feedback", length = 1000)
    private String customerFeedback;

    @Size(max = 2000)
    @Column(name = "internal_notes", length = 2000)
    private String internalNotes;

    @Column(name = "tags")
    private String tags;

    @Column(name = "attachments")
    private String attachments;

    @Min(value = 1)
    @Max(value = 5)
    @Column(name = "escalation_level")
    private Integer escalationLevel;

    @NotNull
    @Column(name = "is_escalated", nullable = false)
    private Boolean isEscalated;

    @Column(name = "last_activity")
    private Instant lastActivity;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @Column(name = "updated_date")
    private Instant updatedDate;

    @Column(name = "resolved_date")
    private Instant resolvedDate;

    @Column(name = "closed_date")
    private Instant closedDate;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "geo_location_id")
    private Long geoLocationId;

    @OneToMany(mappedBy = "ticket")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "sender", "editedByUser", "ticket" }, allowSetters = true)
    private Set<TicketMessage> messages = new HashSet<>();

    @OneToMany(mappedBy = "ticket")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "createdBy", "modifiedBy", "escalatedByUser", "acknowledgedByUser", "ticket" }, allowSetters = true)
    private Set<TicketEscalation> escalations = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "user", "assignedTickets", "agentMetrics", "chatSessions", "createdBy", "modifiedBy", "team", "team" },
        allowSetters = true
    )
    private SupportAgent assignedAgent;

    @ManyToOne
    @JsonIgnoreProperties(value = { "tickets", "agents", "teamMetrics", "createdBy", "modifiedBy" }, allowSetters = true)
    private SupportTeam assignedTeam;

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

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SupportTicket id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketNumber() {
        return this.ticketNumber;
    }

    public SupportTicket ticketNumber(String ticketNumber) {
        this.setTicketNumber(ticketNumber);
        return this;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getSubject() {
        return this.subject;
    }

    public SupportTicket subject(String subject) {
        this.setSubject(subject);
        return this;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return this.description;
    }

    public SupportTicket description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketPriority getPriority() {
        return this.priority;
    }

    public SupportTicket priority(TicketPriority priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return this.status;
    }

    public SupportTicket status(TicketStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public SupportCategory getCategory() {
        return this.category;
    }

    public SupportTicket category(SupportCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(SupportCategory category) {
        this.category = category;
    }

    public String getSubCategory() {
        return this.subCategory;
    }

    public SupportTicket subCategory(String subCategory) {
        this.setSubCategory(subCategory);
        return this;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public TicketSource getSource() {
        return this.source;
    }

    public SupportTicket source(TicketSource source) {
        this.setSource(source);
        return this;
    }

    public void setSource(TicketSource source) {
        this.source = source;
    }

    public Instant getEstimatedResolutionTime() {
        return this.estimatedResolutionTime;
    }

    public SupportTicket estimatedResolutionTime(Instant estimatedResolutionTime) {
        this.setEstimatedResolutionTime(estimatedResolutionTime);
        return this;
    }

    public void setEstimatedResolutionTime(Instant estimatedResolutionTime) {
        this.estimatedResolutionTime = estimatedResolutionTime;
    }

    public Instant getActualResolutionTime() {
        return this.actualResolutionTime;
    }

    public SupportTicket actualResolutionTime(Instant actualResolutionTime) {
        this.setActualResolutionTime(actualResolutionTime);
        return this;
    }

    public void setActualResolutionTime(Instant actualResolutionTime) {
        this.actualResolutionTime = actualResolutionTime;
    }

    public Integer getCustomerSatisfactionRating() {
        return this.customerSatisfactionRating;
    }

    public SupportTicket customerSatisfactionRating(Integer customerSatisfactionRating) {
        this.setCustomerSatisfactionRating(customerSatisfactionRating);
        return this;
    }

    public void setCustomerSatisfactionRating(Integer customerSatisfactionRating) {
        this.customerSatisfactionRating = customerSatisfactionRating;
    }

    public String getCustomerFeedback() {
        return this.customerFeedback;
    }

    public SupportTicket customerFeedback(String customerFeedback) {
        this.setCustomerFeedback(customerFeedback);
        return this;
    }

    public void setCustomerFeedback(String customerFeedback) {
        this.customerFeedback = customerFeedback;
    }

    public String getInternalNotes() {
        return this.internalNotes;
    }

    public SupportTicket internalNotes(String internalNotes) {
        this.setInternalNotes(internalNotes);
        return this;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public String getTags() {
        return this.tags;
    }

    public SupportTicket tags(String tags) {
        this.setTags(tags);
        return this;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public SupportTicket attachments(String attachments) {
        this.setAttachments(attachments);
        return this;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Integer getEscalationLevel() {
        return this.escalationLevel;
    }

    public SupportTicket escalationLevel(Integer escalationLevel) {
        this.setEscalationLevel(escalationLevel);
        return this;
    }

    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public Boolean getIsEscalated() {
        return this.isEscalated;
    }

    public SupportTicket isEscalated(Boolean isEscalated) {
        this.setIsEscalated(isEscalated);
        return this;
    }

    public void setIsEscalated(Boolean isEscalated) {
        this.isEscalated = isEscalated;
    }

    public Instant getLastActivity() {
        return this.lastActivity;
    }

    public SupportTicket lastActivity(Instant lastActivity) {
        this.setLastActivity(lastActivity);
        return this;
    }

    public void setLastActivity(Instant lastActivity) {
        this.lastActivity = lastActivity;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public SupportTicket createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Instant getUpdatedDate() {
        return this.updatedDate;
    }

    public SupportTicket updatedDate(Instant updatedDate) {
        this.setUpdatedDate(updatedDate);
        return this;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Instant getResolvedDate() {
        return this.resolvedDate;
    }

    public SupportTicket resolvedDate(Instant resolvedDate) {
        this.setResolvedDate(resolvedDate);
        return this;
    }

    public void setResolvedDate(Instant resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public Instant getClosedDate() {
        return this.closedDate;
    }

    public SupportTicket closedDate(Instant closedDate) {
        this.setClosedDate(closedDate);
        return this;
    }

    public void setClosedDate(Instant closedDate) {
        this.closedDate = closedDate;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public SupportTicket isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Long getGeoLocationId() {
        return this.geoLocationId;
    }

    public SupportTicket geoLocationId(Long geoLocationId) {
        this.setGeoLocationId(geoLocationId);
        return this;
    }

    public void setGeoLocationId(Long geoLocationId) {
        this.geoLocationId = geoLocationId;
    }

    public Set<TicketMessage> getMessages() {
        return this.messages;
    }

    public void setMessages(Set<TicketMessage> ticketMessages) {
        if (this.messages != null) {
            this.messages.forEach(i -> i.setTicket(null));
        }
        if (ticketMessages != null) {
            ticketMessages.forEach(i -> i.setTicket(this));
        }
        this.messages = ticketMessages;
    }

    public SupportTicket messages(Set<TicketMessage> ticketMessages) {
        this.setMessages(ticketMessages);
        return this;
    }

    public SupportTicket addMessages(TicketMessage ticketMessage) {
        this.messages.add(ticketMessage);
        ticketMessage.setTicket(this);
        return this;
    }

    public SupportTicket removeMessages(TicketMessage ticketMessage) {
        this.messages.remove(ticketMessage);
        ticketMessage.setTicket(null);
        return this;
    }

    public Set<TicketEscalation> getEscalations() {
        return this.escalations;
    }

    public void setEscalations(Set<TicketEscalation> ticketEscalations) {
        if (this.escalations != null) {
            this.escalations.forEach(i -> i.setTicket(null));
        }
        if (ticketEscalations != null) {
            ticketEscalations.forEach(i -> i.setTicket(this));
        }
        this.escalations = ticketEscalations;
    }

    public SupportTicket escalations(Set<TicketEscalation> ticketEscalations) {
        this.setEscalations(ticketEscalations);
        return this;
    }

    public SupportTicket addEscalations(TicketEscalation ticketEscalation) {
        this.escalations.add(ticketEscalation);
        ticketEscalation.setTicket(this);
        return this;
    }

    public SupportTicket removeEscalations(TicketEscalation ticketEscalation) {
        this.escalations.remove(ticketEscalation);
        ticketEscalation.setTicket(null);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public SupportTicket createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public SupportAgent getAssignedAgent() {
        return this.assignedAgent;
    }

    public void setAssignedAgent(SupportAgent supportAgent) {
        this.assignedAgent = supportAgent;
    }

    public SupportTicket assignedAgent(SupportAgent supportAgent) {
        this.setAssignedAgent(supportAgent);
        return this;
    }

    public SupportTeam getAssignedTeam() {
        return this.assignedTeam;
    }

    public void setAssignedTeam(SupportTeam supportTeam) {
        this.assignedTeam = supportTeam;
    }

    public SupportTicket assignedTeam(SupportTeam supportTeam) {
        this.setAssignedTeam(supportTeam);
        return this;
    }

    public UserProfile getCustomer() {
        return this.customer;
    }

    public void setCustomer(UserProfile userProfile) {
        this.customer = userProfile;
    }

    public SupportTicket customer(UserProfile userProfile) {
        this.setCustomer(userProfile);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public SupportTicket product(Product product) {
        this.setProduct(product);
        return this;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public SupportTicket order(Order order) {
        this.setOrder(order);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportTicket)) {
            return false;
        }
        return id != null && id.equals(((SupportTicket) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportTicket{" +
            "id=" + getId() +
            ", ticketNumber='" + getTicketNumber() + "'" +
            ", subject='" + getSubject() + "'" +
            ", description='" + getDescription() + "'" +
            ", priority='" + getPriority() + "'" +
            ", status='" + getStatus() + "'" +
            ", category='" + getCategory() + "'" +
            ", subCategory='" + getSubCategory() + "'" +
            ", source='" + getSource() + "'" +
            ", estimatedResolutionTime='" + getEstimatedResolutionTime() + "'" +
            ", actualResolutionTime='" + getActualResolutionTime() + "'" +
            ", customerSatisfactionRating=" + getCustomerSatisfactionRating() +
            ", customerFeedback='" + getCustomerFeedback() + "'" +
            ", internalNotes='" + getInternalNotes() + "'" +
            ", tags='" + getTags() + "'" +
            ", attachments='" + getAttachments() + "'" +
            ", escalationLevel=" + getEscalationLevel() +
            ", isEscalated='" + getIsEscalated() + "'" +
            ", lastActivity='" + getLastActivity() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", updatedDate='" + getUpdatedDate() + "'" +
            ", resolvedDate='" + getResolvedDate() + "'" +
            ", closedDate='" + getClosedDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", geoLocationId=" + getGeoLocationId() +
            "}";
    }
}
