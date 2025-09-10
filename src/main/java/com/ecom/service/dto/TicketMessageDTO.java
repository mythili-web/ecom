package com.ecom.service.dto;

import com.ecom.domain.enumeration.MessageType;
import com.ecom.domain.enumeration.SenderType;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.ecom.domain.TicketMessage} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TicketMessageDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 2000)
    private String messageText;

    @NotNull
    private MessageType messageType;

    @NotNull
    private SenderType senderType;

    @Size(max = 100)
    private String senderName;

    @NotNull
    private Boolean isInternal;

    private String attachments;

    @NotNull
    private Boolean readByCustomer;

    @NotNull
    private Boolean readByAgent;

    private Instant readDate;

    @NotNull
    private Boolean isEdited;

    private Instant editedDate;

    @NotNull
    private Instant createdDate;

    @NotNull
    private Boolean isActive;

    private UserDTO createdBy;

    private UserDTO modifiedBy;

    private UserDTO sender;

    private UserDTO editedByUser;

    private SupportTicketDTO ticket;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public SenderType getSenderType() {
        return senderType;
    }

    public void setSenderType(SenderType senderType) {
        this.senderType = senderType;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public Boolean getIsInternal() {
        return isInternal;
    }

    public void setIsInternal(Boolean isInternal) {
        this.isInternal = isInternal;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Boolean getReadByCustomer() {
        return readByCustomer;
    }

    public void setReadByCustomer(Boolean readByCustomer) {
        this.readByCustomer = readByCustomer;
    }

    public Boolean getReadByAgent() {
        return readByAgent;
    }

    public void setReadByAgent(Boolean readByAgent) {
        this.readByAgent = readByAgent;
    }

    public Instant getReadDate() {
        return readDate;
    }

    public void setReadDate(Instant readDate) {
        this.readDate = readDate;
    }

    public Boolean getIsEdited() {
        return isEdited;
    }

    public void setIsEdited(Boolean isEdited) {
        this.isEdited = isEdited;
    }

    public Instant getEditedDate() {
        return editedDate;
    }

    public void setEditedDate(Instant editedDate) {
        this.editedDate = editedDate;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public UserDTO getSender() {
        return sender;
    }

    public void setSender(UserDTO sender) {
        this.sender = sender;
    }

    public UserDTO getEditedByUser() {
        return editedByUser;
    }

    public void setEditedByUser(UserDTO editedByUser) {
        this.editedByUser = editedByUser;
    }

    public SupportTicketDTO getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicketDTO ticket) {
        this.ticket = ticket;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TicketMessageDTO)) {
            return false;
        }

        TicketMessageDTO ticketMessageDTO = (TicketMessageDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ticketMessageDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TicketMessageDTO{" +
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
            ", createdBy=" + getCreatedBy() +
            ", modifiedBy=" + getModifiedBy() +
            ", sender=" + getSender() +
            ", editedByUser=" + getEditedByUser() +
            ", ticket=" + getTicket() +
            "}";
    }
}
