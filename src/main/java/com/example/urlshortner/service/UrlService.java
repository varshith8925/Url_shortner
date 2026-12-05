
package com.example.urlshortner.service;

import com.example.urlshortner.dto.CreateUrlRequest;
import com.example.urlshortner.dto.UrlResponse;
import com.example.urlshortner.entity.Url;
import com.example.urlshortner.enums.UrlStatus;
import com.example.urlshortner.repository.UrlRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int CODE_LENGTH = 6;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${app.base-url:http://localhost:8080/}")
    private String baseUrl;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    // Generate a unique short code
    private String generateShortCode() {

        StringBuilder code = new StringBuilder();

        for (int i = 0; i < CODE_LENGTH; i++) {
            int index = RANDOM.nextInt(CHARACTERS.length());
            code.append(CHARACTERS.charAt(index));
        }

        return code.toString();
    }

    private void validateUrl(String originalUrl) {

        try {
            URI uri = URI.create(originalUrl);

            if (!("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null) {

                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid URL"
            );
        }
    }

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {

        validateUrl(request.getOriginalUrl());

        String shortCode;

        do {
            shortCode = generateShortCode();
        } while (urlRepository.existsByShortCode(shortCode));

        Url url = new Url();

        url.setOriginalUrl(request.getOriginalUrl());
        url.setShortCode(shortCode);
        url.setStatus(UrlStatus.ACTIVE);
        url.setClickCount(0L);
        url.setExpiresAt(request.getExpireAt());

        Url savedUrl = urlRepository.save(url);

        return convertToResponse(savedUrl);
    }

    // Get original URL for redirection
    @Transactional
    public String getOriginalUrl(String shortCode) {

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short URL not found"
                ));

        checkExpiry(url);

        if (url.getStatus() != UrlStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "Short URL is not active"
            );
        }

        url.setClickCount(url.getClickCount() + 1);
        url.setLastAccessedAt(LocalDateTime.now());

        urlRepository.save(url);

        return url.getOriginalUrl();
    }

    // Get URL statistics
    @Transactional
    public UrlResponse getUrlStats(String shortCode) {

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short URL not found"
                ));

        checkExpiry(url);

        return convertToResponse(url);
    }

    // Check URL expiration
    private void checkExpiry(Url url) {

        if (url.getExpiresAt() != null
                && !LocalDateTime.now().isBefore(url.getExpiresAt())) {

            url.setStatus(UrlStatus.EXPIRED);
            urlRepository.save(url);
        }
    }

    // Convert entity to response DTO
    private UrlResponse convertToResponse(Url url) {

        return new UrlResponse(
                url.getOriginalUrl(),
                url.getShortCode(),
                baseUrl + url.getShortCode(),
                url.getStatus() == UrlStatus.ACTIVE,
                url.getStatus(),
                url.getClickCount(),
                url.getCreatedAt(),
                url.getExpiresAt(),
                url.getLastAccessedAt()
        );
    }
}
