package com.ecom.domain;

import com.ecom.domain.enumeration.SenderType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.time.Instant;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ChatMessage.
 */
@Entity
@Table(name = "chat_message")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "chatmessage")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChatMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 1000)
    @Column(name = "message_text", length = 1000, nullable = false)
    private String messageText;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false)
    private SenderType senderType;

    @Size(max = 100)
    @Column(name = "sender_name", length = 100)
    private String senderName;

    @NotNull
    @Column(name = "message_time", nullable = false)
    private Instant messageTime;

    @NotNull
    @Column(name = "is_read", nullable = false)
    private Boolean isRead;

    @Column(name = "read_time")
    private Instant readTime;

    @Column(name = "attachments")
    private String attachments;

    @NotNull
    @Column(name = "is_system_message", nullable = false)
    private Boolean isSystemMessage;

    @Min(value = 1)
    @Column(name = "message_sequence")
    private Integer messageSequence;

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
    @JsonIgnoreProperties(value = { "messages", "createdBy", "modifiedBy", "customer", "agent" }, allowSetters = true)
    private ChatSession session;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ChatMessage id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessageText() {
        return this.messageText;
    }

    public ChatMessage messageText(String messageText) {
        this.setMessageText(messageText);
        return this;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public SenderType getSenderType() {
        return this.senderType;
    }

    public ChatMessage senderType(SenderType senderType) {
        this.setSenderType(senderType);
        return this;
    }

    public void setSenderType(SenderType senderType) {
        this.senderType = senderType;
    }

    public String getSenderName() {
        return this.senderName;
    }

    public ChatMessage senderName(String senderName) {
        this.setSenderName(senderName);
        return this;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public Instant getMessageTime() {
        return this.messageTime;
    }

    public ChatMessage messageTime(Instant messageTime) {
        this.setMessageTime(messageTime);
        return this;
    }

    public void setMessageTime(Instant messageTime) {
        this.messageTime = messageTime;
    }

    public Boolean getIsRead() {
        return this.isRead;
    }

    public ChatMessage isRead(Boolean isRead) {
        this.setIsRead(isRead);
        return this;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public Instant getReadTime() {
        return this.readTime;
    }

    public ChatMessage readTime(Instant readTime) {
        this.setReadTime(readTime);
        return this;
    }

    public void setReadTime(Instant readTime) {
        this.readTime = readTime;
    }

    public String getAttachments() {
        return this.attachments;
    }

    public ChatMessage attachments(String attachments) {
        this.setAttachments(attachments);
        return this;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Boolean getIsSystemMessage() {
        return this.isSystemMessage;
    }

    public ChatMessage isSystemMessage(Boolean isSystemMessage) {
        this.setIsSystemMessage(isSystemMessage);
        return this;
    }

    public void setIsSystemMessage(Boolean isSystemMessage) {
        this.isSystemMessage = isSystemMessage;
    }

    public Integer getMessageSequence() {
        return this.messageSequence;
    }

    public ChatMessage messageSequence(Integer messageSequence) {
        this.setMessageSequence(messageSequence);
        return this;
    }

    public void setMessageSequence(Integer messageSequence) {
        this.messageSequence = messageSequence;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public ChatMessage isActive(Boolean isActive) {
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

    public ChatMessage createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    public User getModifiedBy() {
        return this.modifiedBy;
    }

    public void setModifiedBy(User user) {
        this.modifiedBy = user;
    }

    public ChatMessage modifiedBy(User user) {
        this.setModifiedBy(user);
        return this;
    }

    public User getSender() {
        return this.sender;
    }

    public void setSender(User user) {
        this.sender = user;
    }

    public ChatMessage sender(User user) {
        this.setSender(user);
        return this;
    }

    public ChatSession getSession() {
        return this.session;
    }

    public void setSession(ChatSession chatSession) {
        this.session = chatSession;
    }

    public ChatMessage session(ChatSession chatSession) {
        this.setSession(chatSession);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChatMessage)) {
            return false;
        }
        return id != null && id.equals(((ChatMessage) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChatMessage{" +
            "id=" + getId() +
            ", messageText='" + getMessageText() + "'" +
            ", senderType='" + getSenderType() + "'" +
            ", senderName='" + getSenderName() + "'" +
            ", messageTime='" + getMessageTime() + "'" +
            ", isRead='" + getIsRead() + "'" +
            ", readTime='" + getReadTime() + "'" +
            ", attachments='" + getAttachments() + "'" +
            ", isSystemMessage='" + getIsSystemMessage() + "'" +
            ", messageSequence=" + getMessageSequence() +
            ", isActive='" + getIsActive() + "'" +
            "}";
    }
}
