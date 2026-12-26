package com.sporty.feeds.mapper;

import com.sporty.feeds.domain.BetSettlementMessage;
import com.sporty.feeds.domain.Market;
import com.sporty.feeds.domain.OddsChangeMessage;
import com.sporty.feeds.domain.Provider;
import com.sporty.feeds.domain.Selection;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Creates standard messages and fills in the fields that this service generates itself. */
@Component
public class StandardMessageFactory {

    OddsChangeMessage oddsChange(Provider provider, String eventId, Map<Selection, BigDecimal> odds) {
        return new OddsChangeMessage(
                UUID.randomUUID(), provider, eventId, Market.MATCH_RESULT_1X2, Instant.now(), odds);
    }

    BetSettlementMessage betSettlement(Provider provider, String eventId, Selection outcome) {
        return new BetSettlementMessage(
                UUID.randomUUID(), provider, eventId, Market.MATCH_RESULT_1X2, Instant.now(), outcome);
    }
}
