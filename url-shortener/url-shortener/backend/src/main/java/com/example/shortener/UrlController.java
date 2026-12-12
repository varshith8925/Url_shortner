package com.example.shortener;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Map;

@RestController
public class UrlController {

    public record ShortenRequest(String url) {}
    public record ShortenResponse(String code, String shortUrl, String longUrl) {}

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/api/shorten")
    public ShortenResponse shorten(@RequestBody ShortenRequest request) {
        String code = service.shorten(request.url());
        return new ShortenResponse(code, service.toShortUrl(code), request.url().trim());
    }

    /** Public redirect endpoint: GET /aB3xY -> 302 to the long url. */
    @GetMapping("/{code:[0-9A-Za-z]{1,10}}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String longUrl = service.resolve(code).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short link not found"));
        // 302 (not 301) so browsers don't cache it: lets you add click tracking, expiry or edits later.
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create(longUrl).toString())
                .build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}
