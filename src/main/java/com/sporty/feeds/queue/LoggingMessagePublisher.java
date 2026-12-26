package com.sporty.feeds.queue;

import com.sporty.feeds.domain.FeedMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Mock queue: logs each message as the JSON that a real broker would receive. */
@Component
@RequiredArgsConstructor
public class LoggingMessagePublisher implements MessagePublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingMessagePublisher.class);

    private final JsonMapper jsonMapper;

    @Override
    public void publish(FeedMessage message) {
        log.info("Published to queue: {}", jsonMapper.writeValueAsString(message));
    }
}
