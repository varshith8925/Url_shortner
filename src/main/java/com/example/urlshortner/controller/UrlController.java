
package com.example.urlshortner.controller;

import java.net.URI;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.urlshortner.dto.CreateUrlRequest;
import com.example.urlshortner.dto.UrlResponse;
import com.example.urlshortner.service.UrlService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/urls")
@Tag(
    name = "URL Management",
    description = "APIs for creating and managing shortened URLs"
)
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    // Create short URL
    @PostMapping
    @Operation(
    summary = "Create Short URL",
    description = "Converts a long URL into a unique shortened URL"
)
    public ResponseEntity<UrlResponse> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request) {

        UrlResponse response = urlService.createShortUrl(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Redirect to original URL
    @GetMapping("/{shortCode}")
    @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Short URL created successfully"
    ),
    @ApiResponse(
        responseCode = "400",
        description = "Invalid URL provided"
    ),
    @ApiResponse(
        responseCode = "500",
        description = "Internal server error"
    )
})
    public ResponseEntity<Void> redirectUrl(
            @PathVariable String shortCode) {

        String originalUrl = urlService.getOriginalUrl(shortCode);

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(originalUrl));

        return ResponseEntity.status(HttpStatus.FOUND)
                .headers(headers)
                .build();
    }

    @GetMapping("/{shortCode}/stats")
    public ResponseEntity<UrlResponse> getUrlStats(
            @PathVariable String shortCode) {

        UrlResponse response = urlService.getUrlStats(shortCode);

        return ResponseEntity.ok(response);
    }
}
