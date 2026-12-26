package com.sporty.feeds.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;

@Getter
public final class BetSettlementMessage extends FeedMessage {

    private final Selection outcome;

    public BetSettlementMessage(
            UUID messageId,
            Provider provider,
            String eventId,
            Market market,
            Instant receivedAt,
            Selection outcome) {
        super(messageId, MessageType.BET_SETTLEMENT, provider, eventId, market, receivedAt);
        this.outcome = outcome;
    }
}
