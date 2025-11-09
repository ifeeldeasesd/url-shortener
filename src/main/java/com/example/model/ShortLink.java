package com.example.model;

import com.example.service.ConfigManager;

import java.time.LocalDateTime;
import java.util.UUID;

public class ShortLink {
    private String originalUrl;
    private String shortUrl;
    private String shortCode;
    private UUID ownerId;
    private int clickCount;
    private int clickLimit;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public ShortLink(String originalUrl, String shortCode, UUID ownerId) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.shortUrl = ConfigManager.getBaseUrl() + "/" + shortCode;
        this.ownerId = ownerId;
        this.clickCount = 0;
        this.clickLimit = ConfigManager.getDefaultClickLimit();
        this.createdAt = LocalDateTime.now();
        this.expiresAt = createdAt.plusHours(ConfigManager.getLinkTtlHours());
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isLimitReached() {
        return clickCount >= clickLimit;
    }

    public boolean isActive() {
        return !isExpired() && !isLimitReached();
    }

    public void incrementClickCount() {
        this.clickCount++;
    }

    public void setClickLimit(int clickLimit) {
        this.clickLimit = clickLimit;
    }

    // Геттеры
    public String getOriginalUrl() { return originalUrl; }
    public String getShortUrl() { return shortUrl; }
    public String getShortCode() { return shortCode; }
    public UUID getOwnerId() { return ownerId; }
    public int getClickCount() { return clickCount; }
    public int getClickLimit() { return clickLimit; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }

    public String getInfo() {
        return String.format("%s -> %s (переходов: %d/%d, истекает: %s)",
                shortUrl, originalUrl, clickCount, clickLimit, expiresAt);
    }
}