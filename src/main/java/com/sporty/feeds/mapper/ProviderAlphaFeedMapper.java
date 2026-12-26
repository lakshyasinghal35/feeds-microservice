package com.sporty.feeds.mapper;

import com.sporty.feeds.domain.FeedMessage;
import com.sporty.feeds.domain.Provider;
import com.sporty.feeds.dto.request.ProviderAlphaFeedRequest;
import com.sporty.feeds.exception.InvalidFeedMessageException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProviderAlphaFeedMapper implements FeedMapper<ProviderAlphaFeedRequest> {

    private static final String ODDS_TYPE = "odds_update";
    private static final String SETTLEMENT_TYPE = "settlement";
    private static final SelectionReader SELECTIONS = new SelectionReader("1", "X", "2");

    private final StandardMessageFactory messageFactory;

    @Override
    public FeedMessage toStandardMessage(ProviderAlphaFeedRequest request) {
        return switch (request.getMessageType()) {
            case ODDS_TYPE -> messageFactory.oddsChange(
                    Provider.PROVIDER_ALPHA, request.getEventId(), SELECTIONS.readOdds("values", request.getValues()));
            case SETTLEMENT_TYPE -> messageFactory.betSettlement(
                    Provider.PROVIDER_ALPHA, request.getEventId(), SELECTIONS.readOutcome("outcome", request.getOutcome()));
            default -> throw new InvalidFeedMessageException(
                    "msg_type must be one of %s, %s".formatted(ODDS_TYPE, SETTLEMENT_TYPE));
        };
    }
}
