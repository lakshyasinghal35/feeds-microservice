package com.sporty.feeds.mapper;

import com.sporty.feeds.domain.FeedMessage;
import com.sporty.feeds.domain.Provider;
import com.sporty.feeds.domain.Selection;
import com.sporty.feeds.dto.request.ProviderBetaFeedRequest;
import com.sporty.feeds.dto.request.ProviderBetaOdds;
import com.sporty.feeds.exception.InvalidFeedMessageException;
import java.math.BigDecimal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProviderBetaFeedMapper implements FeedMapper<ProviderBetaFeedRequest> {

    private static final String ODDS_TYPE = "ODDS";
    private static final String SETTLEMENT_TYPE = "SETTLEMENT";
    private static final SelectionReader SELECTIONS = new SelectionReader("home", "draw", "away");

    private final StandardMessageFactory messageFactory;

    @Override
    public FeedMessage toStandardMessage(ProviderBetaFeedRequest request) {
        return switch (request.getType()) {
            case ODDS_TYPE -> messageFactory.oddsChange(
                    Provider.PROVIDER_BETA, request.getEventId(), readOdds(request.getOdds()));
            case SETTLEMENT_TYPE -> messageFactory.betSettlement(
                    Provider.PROVIDER_BETA, request.getEventId(), SELECTIONS.readOutcome("result", request.getResult()));
            default -> throw new InvalidFeedMessageException(
                    "type must be one of %s, %s".formatted(ODDS_TYPE, SETTLEMENT_TYPE));
        };
    }

    private static Map<Selection, BigDecimal> readOdds(ProviderBetaOdds odds) {
        if (odds == null) {
            throw new InvalidFeedMessageException("odds is required");
        }
        return SELECTIONS.readOdds("odds", odds.getHome(), odds.getDraw(), odds.getAway());
    }
}
