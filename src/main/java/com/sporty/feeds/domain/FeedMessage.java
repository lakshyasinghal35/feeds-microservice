package com.sporty.feeds.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The standard internal message that every provider's messages are converted to. */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class FeedMessage {

    private final UUID messageId;
    private final MessageType type;
    private final Provider provider;
    private final String eventId;
    private final Market market;
    private final Instant receivedAt;
}
