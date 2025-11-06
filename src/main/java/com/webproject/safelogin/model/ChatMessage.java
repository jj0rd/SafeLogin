package com.webproject.safelogin.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(nullable = false)
    private LocalDateTime timestamp;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "receiver_id")
    private User receiver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageType type = MessageType.PUBLIC;

    // 🔹 JSON-only field (not stored in DB)
    @Transient
    private String receiverEmail;

    public ChatMessage() {
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getContent() { return content; }

    public void setContent(String content) { this.content = content; }

    public LocalDateTime getTimestamp() { return timestamp; }

    public User getSender() { return sender; }

    public void setSender(User sender) { this.sender = sender; }

    public User getReceiver() { return receiver; }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
        if (receiver != null) this.type = MessageType.PRIVATE;
    }

    public String getReceiverEmail() { return receiverEmail; }

    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }

    public MessageType getType() { return type; }

    public void setType(MessageType type) { this.type = type; }

    public boolean isPrivate() { return receiver != null; }

    public boolean isPublic() { return receiver == null; }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "id=" + id +
                ", content='" + content + '\'' +
                ", sender=" + (sender != null ? sender.getEmail() : "null") +
                ", receiver=" + (receiver != null ? receiver.getEmail() : "null") +
                ", type=" + type +
                '}';
    }
}

enum MessageType {
    PUBLIC, PRIVATE, SYSTEM
}
