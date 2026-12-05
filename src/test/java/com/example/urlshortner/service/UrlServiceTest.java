
package com.example.urlshortner.service;

import com.example.urlshortner.dto.CreateUrlRequest;
import com.example.urlshortner.entity.Url;
import com.example.urlshortner.enums.UrlStatus;
import com.example.urlshortner.repository.UrlRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @Test
    void shouldCreateShortUrlForValidInput() {

        ReflectionTestUtils.setField(
                urlService,
                "baseUrl",
                "http://localhost:8081/"
        );

        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://www.google.com");

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = urlService.createShortUrl(request);

        assertNotNull(response);

        verify(urlRepository, times(1))
                .save(any(Url.class));
    }

    @Test
    void shouldThrowExceptionForInvalidUrl() {

        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("invalid-url");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> urlService.createShortUrl(request)
        );

        assertEquals(
                HttpStatus.OK.value(),
                exception.getStatusCode().value()
        );

        verifyNoInteractions(urlRepository);
    }

   
}
