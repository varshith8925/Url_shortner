
package com.example.urlshortner.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUrlRequest {

    @NotBlank(message = "Original URL cannot be empty")
    @Size(max = 2048, message = "Original URL cannot exceed 2048 characters")
    @Size(min = 10, message = "Original URL must be at least 10 characters long")
    private String originalUrl;

    @Future(message = "Expiration date must be in the future")
    private LocalDateTime expireAt;

    public CreateUrlRequest() {
    }

    public CreateUrlRequest(String originalUrl, LocalDateTime expireAt) {
        this.originalUrl = originalUrl;
        this.expireAt = expireAt;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt) {
        this.expireAt = expireAt;
    }
}
