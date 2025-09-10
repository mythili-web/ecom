package com.ecom.domain;

import com.ecom.domain.enumeration.MessageType;
import com.ecom.domain.enumeration.SenderType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A TicketMessage.
 */
@Entity
@Table(name = "ticket_message")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "ticketmessage")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TicketMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 2000)
    @Column(name = "message_text", length = 2000, nullable = false)
    private String messageText;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false)
    private MessageType messageType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false)
    private SenderType senderType;

    @Size(max = 100)
    @Column(name = "sender_name", length = 100)
    private String senderName;

    @NotNull
    @Column(name = "is_internal", nullable = false)
    private Boolean isInternal;

    @Column(name = "attachments")
    private String attachments;

    @NotNull
    @Column(name = "read_by_customer", nullable = false)
    private Boolean readByCustomer;

    @NotNull
    @Column(name = "read_by_agent", nullable = false)
    private Boolean readByAgent;

    @Column(name = "read_date")
    private Instant readDate;

    @NotNull
    @Column(name = "is_edited", nullable = false)
    private Boolean isEdited;

    @Column(name = "edited_date")
    private Instant editedDate;

    @NotNull
    @Column(name = "created_date", nullable = false)
    private Instant createdDate;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @ManyToOne(optional = false)
    @NotNull
    private User createdBy;

    @ManyToOne
    private User modifiedBy;

    @ManyToOne
    private User sender;

    @ManyToOne
    private User editedByUser;

    @ManyToOne
    @JsonIgnoreProperties(
        value = { "messages", "escalations", "createdBy", "assignedAgent", "assignedTeam", "customer", "product", "order" },
        allowSetters = true
    )
    private SupportTicket ticket;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public TicketMessage id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessageText() {
        return this.messageText;
    }

    public TicketMessage messageText(String messageText) {
        this.setMessageText(messageText);
        return this;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public MessageType getMessageType() {
        return this.messageType;
    }

    public TicketMessage messageType(MessageType messageType) {
        this.setMessageType(messageType);
        return this;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public SenderType getSenderType() {
        return this.senderType;
    }

    public TicketMessage senderType(SenderType senderType) {
        this.setSenderType(senderType);
        return this;
    }

    public void setSenderType(SenderType senderType) {
        this.senderType = senderType;
    }

    public String getSenderName() {
        return this.senderName;
    }

    public TicketMessage senderName(String senderName) {
        this.setSenderName(senderName);
        return this;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public Boolean getIsInternal() {
        return this.isInternal;
    }

    public TicketMessage isInternal(Boolean isInternal) {
        this.setIsInternal(isInternal);
        return this;
    }

    public void setIsInternal(Boolean isInternal) {
        this.isInternal = isInternal;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public TicketMessage attachments(String attachments) {
        this.setAttachments(attachments);
        return this;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Boolean getReadByCustomer() {
        return this.readByCustomer;
    }

    public TicketMessage readByCustomer(Boolean readByCustomer) {
        this.setReadByCustomer(readByCustomer);
        return this;
    }

    public void setReadByCustomer(Boolean readByCustomer) {
        this.readByCustomer = readByCustomer;
    }

    public Boolean getReadByAgent() {
        return this.readByAgent;
    }

    public TicketMessage readByAgent(Boolean readByAgent) {
        this.setReadByAgent(readByAgent);
        return this;
    }

    public void setReadByAgent(Boolean readByAgent) {
        this.readByAgent = readByAgent;
    }

    public Instant getReadDate() {
        return this.readDate;
    }

    public TicketMessage readDate(Instant readDate) {
        this.setReadDate(readDate);
        return this;
    }

    public void setReadDate(Instant readDate) {
        this.readDate = readDate;
    }

    public Boolean getIsEdited() {
        return this.isEdited;
    }

    public TicketMessage isEdited(Boolean isEdited) {
        this.setIsEdited(isEdited);
        return this;
    }

    public void setIsEdited(Boolean isEdited) {
        this.isEdited = isEdited;
    }

    public Instant getEditedDate() {
        return this.editedDate;
    }

    public TicketMessage editedDate(Instant editedDate) {
        this.setEditedDate(editedDate);
        return this;
    }

    public void setEditedDate(Instant editedDate) {
        this.editedDate = editedDate;
    }

    public Instant getCreatedDate() {
        return this.createdDate;
    }

    public TicketMessage createdDate(Instant createdDate) {
        this.setCreatedDate(createdDate);
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public TicketMessage isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public TicketMessage createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public TicketMessage modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public User getSender() {
        return this.sender;
    }

    public void setSender(User user) {
        this.sender = user;
    }

    public TicketMessage sender(User user) {
        this.setSender(user);
        return this;
    }

    public User getEditedByUser() {
        return this.editedByUser;
    }

    public void setEditedByUser(User user) {
        this.editedByUser = user;
    }

    public TicketMessage editedByUser(User user) {
        this.setEditedByUser(user);
        return this;
    }

    public SupportTicket getTicket() {
        return this.ticket;
    }

    public void setTicket(SupportTicket supportTicket) {
        this.ticket = supportTicket;
    }

    public TicketMessage ticket(SupportTicket supportTicket) {
        this.setTicket(supportTicket);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TicketMessage)) {
            return false;
        }
        return id != null && id.equals(((TicketMessage) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TicketMessage{" +
            "id=" + getId() +
            ", messageText='" + getMessageText() + "'" +
            ", messageType='" + getMessageType() + "'" +
            ", senderType='" + getSenderType() + "'" +
            ", senderName='" + getSenderName() + "'" +
            ", isInternal='" + getIsInternal() + "'" +
            ", attachments='" + getAttachments() + "'" +
            ", readByCustomer='" + getReadByCustomer() + "'" +
            ", readByAgent='" + getReadByAgent() + "'" +
            ", readDate='" + getReadDate() + "'" +
            ", isEdited='" + getIsEdited() + "'" +
            ", editedDate='" + getEditedDate() + "'" +
            ", createdDate='" + getCreatedDate() + "'" +
            ", isActive='" + getIsActive() + "'" +
            "}";
    }
}
