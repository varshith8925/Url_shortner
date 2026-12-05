
package com.example.urlshortner.dto;

import java.time.LocalDateTime;

import com.example.urlshortner.enums.UrlStatus;

public class UrlResponse {

    private String originalUrl;
    private String shortCode;
    private String shortUrl;
    private Boolean active;
    private UrlStatus status;
    private Long clickCount;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime lastAccessedAt;

    public UrlResponse(
            String originalUrl,
            String shortCode,
            String shortUrl,
            Boolean active,
            UrlStatus status,
            Long clickCount,
            LocalDateTime createdAt,
            LocalDateTime expiresAt,
            LocalDateTime lastAccessedAt) {

        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.active = active;
        this.status = status;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.lastAccessedAt = lastAccessedAt;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public Boolean getActive() {
        return active;
    }

    public UrlStatus getStatus() {
        return status;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }
}
