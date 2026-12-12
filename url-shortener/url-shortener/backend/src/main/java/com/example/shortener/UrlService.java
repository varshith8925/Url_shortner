package com.example.shortener;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class UrlService {

    private static final int MAX_URL_LENGTH = 2048;

    private final UrlRepository repository;
    private final String baseUrl;
    private final String ownHost;

    public UrlService(UrlRepository repository, @Value("${app.base-url}") String baseUrl) {
        this.repository = repository;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.ownHost = URI.create(this.baseUrl).getHost();
    }

    /** Steps 1-4 of the design: store long url -> get id -> base62(id) -> short code. */
    public String shorten(String rawUrl) {
        String url = validate(rawUrl);
        String hash = sha256(url);

        UrlMapping mapping = repository.findByUrlHash(hash).orElseGet(() -> {
            try {
                return repository.save(new UrlMapping(url, hash)); // id assigned here
            } catch (DataIntegrityViolationException race) {
                // two requests inserted the same url at once; the other one won
                return repository.findByUrlHash(hash).orElseThrow(() -> race);
            }
        });
        return Base62.encode(mapping.getId());
    }

    /** Reverse: base62 decode -> primary key lookup -> long url. */
    public Optional<String> resolve(String code) {
        try {
            return repository.findById(Base62.decode(code)).map(UrlMapping::getLongUrl);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public String toShortUrl(String code) {
        return baseUrl + "/" + code;
    }

    private String validate(String raw) {
        if (raw == null || raw.isBlank()) throw new IllegalArgumentException("Enter a URL to shorten.");
        String url = raw.trim();
        if (url.length() > MAX_URL_LENGTH)
            throw new IllegalArgumentException("URL is too long (max " + MAX_URL_LENGTH + " characters).");
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("That doesn't look like a valid URL.");
        }
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https")))
            throw new IllegalArgumentException("URL must start with http:// or https://");
        if (uri.getHost() == null)
            throw new IllegalArgumentException("URL must include a host name.");
        if (uri.getHost().equalsIgnoreCase(ownHost))
            throw new IllegalArgumentException("That is already a link from this service.");
        return url;
    }

    private static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
