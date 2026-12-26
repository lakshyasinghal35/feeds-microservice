package com.sporty.feeds.controller;

import com.sporty.feeds.dto.request.ProviderBetaFeedRequest;
import com.sporty.feeds.mapper.ProviderBetaFeedMapper;
import com.sporty.feeds.service.FeedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProviderBetaController {

    private final FeedService feedService;
    private final ProviderBetaFeedMapper mapper;

    @PostMapping(path = "/provider-beta/feed", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void receive(@Valid @RequestBody ProviderBetaFeedRequest request) {
        feedService.process(request, mapper);
    }
}
