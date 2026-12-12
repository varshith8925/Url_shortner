package com.example.shortener;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "urls")
public class UrlMapping {

    // Sequence starts high so short codes are at least 5 characters long
    // and the first ids are not trivially guessable (1, 2, 3 ...).
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "url_seq")
    @SequenceGenerator(name = "url_seq", sequenceName = "url_id_seq",
            initialValue = 100_000_000, allocationSize = 1)
    private Long id;

    @Column(name = "long_url", nullable = false, columnDefinition = "TEXT")
    private String longUrl;

    // SHA-256 of the long url: gives a small, indexable unique key so the same
    // long url always maps to the same short code (long TEXT can't be indexed reliably).
    @Column(name = "url_hash", nullable = false, unique = true, length = 64)
    private String urlHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected UrlMapping() {}

    public UrlMapping(String longUrl, String urlHash) {
        this.longUrl = longUrl;
        this.urlHash = urlHash;
    }

    public Long getId() { return id; }
    public String getLongUrl() { return longUrl; }
    public String getUrlHash() { return urlHash; }
    public Instant getCreatedAt() { return createdAt; }
}
