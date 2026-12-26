package com.sporty.feeds.service;

import com.sporty.feeds.mapper.FeedMapper;
import com.sporty.feeds.queue.MessagePublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeedService {

    private final MessagePublisher publisher;

    /** Converts a provider's request and publishes the result. Nothing is published if conversion fails. */
    public <T> void process(T request, FeedMapper<T> mapper) {
        publisher.publish(mapper.toStandardMessage(request));
    }
}
