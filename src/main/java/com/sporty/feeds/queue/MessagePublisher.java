package com.sporty.feeds.queue;

import com.sporty.feeds.domain.FeedMessage;

/** Sends standard messages to the queue. Implement this to connect a real broker. */
public interface MessagePublisher {

    void publish(FeedMessage message);
}
