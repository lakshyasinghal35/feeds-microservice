package com.sporty.feeds.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;

@Getter
public final class OddsChangeMessage extends FeedMessage {

    private final Map<Selection, BigDecimal> odds;

    public OddsChangeMessage(
            UUID messageId,
            Provider provider,
            String eventId,
            Market market,
            Instant receivedAt,
            Map<Selection, BigDecimal> odds) {
        super(messageId, MessageType.ODDS_CHANGE, provider, eventId, market, receivedAt);
        this.odds = Collections.unmodifiableMap(new EnumMap<>(odds));
    }
}
