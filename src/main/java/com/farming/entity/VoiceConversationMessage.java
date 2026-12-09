package com.farming.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Persists AgriVoice chat messages for logged-in farmers.
 */
@Entity
@Table(name = "voice_conversations")
public class VoiceConversationMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String userEmail;

    @Column(nullable = false, length = 20)
    private String sender;

    @Column(nullable = false, length = 20)
    private String languageCode;

    @Column(nullable = false, length = 2500)
    private String messageText;

    @Column(length = 120)
    private String navigationRoute;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public String getNavigationRoute() {
        return navigationRoute;
    }

    public void setNavigationRoute(String navigationRoute) {
        this.navigationRoute = navigationRoute;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
