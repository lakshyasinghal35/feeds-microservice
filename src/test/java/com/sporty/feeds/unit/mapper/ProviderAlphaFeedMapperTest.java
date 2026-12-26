package com.sporty.feeds.unit.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sporty.feeds.domain.BetSettlementMessage;
import com.sporty.feeds.domain.Market;
import com.sporty.feeds.domain.MessageType;
import com.sporty.feeds.domain.OddsChangeMessage;
import com.sporty.feeds.domain.Provider;
import com.sporty.feeds.domain.Selection;
import com.sporty.feeds.dto.request.ProviderAlphaFeedRequest;
import com.sporty.feeds.dto.request.ProviderAlphaOdds;
import com.sporty.feeds.exception.InvalidFeedMessageException;
import com.sporty.feeds.mapper.ProviderAlphaFeedMapper;
import com.sporty.feeds.mapper.StandardMessageFactory;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProviderAlphaFeedMapperTest {

    private static final String EVENT_ID = "ev123";

    private final ProviderAlphaFeedMapper mapper = new ProviderAlphaFeedMapper(new StandardMessageFactory());

    @Test
    void should_mapEveryField_when_messageIsOddsChange() {
        Instant before = Instant.now();

        var message = mapper.toStandardMessage(odds("2.0", "3.1", "3.8"));

        assertThat(message).isInstanceOfSatisfying(OddsChangeMessage.class, odds -> {
            assertThat(odds.getMessageId()).isNotNull();
            assertThat(odds.getType()).isEqualTo(MessageType.ODDS_CHANGE);
            assertThat(odds.getProvider()).isEqualTo(Provider.PROVIDER_ALPHA);
            assertThat(odds.getEventId()).isEqualTo(EVENT_ID);
            assertThat(odds.getMarket()).isEqualTo(Market.MATCH_RESULT_1X2);
            assertThat(odds.getReceivedAt()).isBetween(before, Instant.now());
            assertThat(odds.getOdds()).containsExactlyInAnyOrderEntriesOf(Map.of(
                    Selection.HOME, new BigDecimal("2.0"),
                    Selection.DRAW, new BigDecimal("3.1"),
                    Selection.AWAY, new BigDecimal("3.8")));
        });
    }

    @ParameterizedTest
    @CsvSource({"1, HOME", "X, DRAW", "2, AWAY"})
    void should_mapOutcome_when_messageIsSettlement(String providerOutcome, Selection expected) {
        var message = mapper.toStandardMessage(settlement(providerOutcome));

        assertThat(message).isInstanceOfSatisfying(BetSettlementMessage.class, settlement -> {
            assertThat(settlement.getType()).isEqualTo(MessageType.BET_SETTLEMENT);
            assertThat(settlement.getProvider()).isEqualTo(Provider.PROVIDER_ALPHA);
            assertThat(settlement.getEventId()).isEqualTo(EVENT_ID);
            assertThat(settlement.getOutcome()).isEqualTo(expected);
        });
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown", "home"})
    void should_reject_when_outcomeIsNotRecognised(String outcome) {
        assertThatThrownBy(() -> mapper.toStandardMessage(settlement(outcome)))
                .isInstanceOf(InvalidFeedMessageException.class)
                .hasMessage("outcome must be one of 1, X, 2");
    }

    @Test
    void should_reject_when_typeIsUnknown() {
        var request = new ProviderAlphaFeedRequest("unknown", EVENT_ID, null, null);

        assertThatThrownBy(() -> mapper.toStandardMessage(request))
                .isInstanceOf(InvalidFeedMessageException.class)
                .hasMessage("msg_type must be one of odds_update, settlement");
    }

    @Test
    void should_reject_when_oddsAreMissing() {
        var request = new ProviderAlphaFeedRequest("odds_update", EVENT_ID, null, null);

        assertThatThrownBy(() -> mapper.toStandardMessage(request))
                .isInstanceOf(InvalidFeedMessageException.class)
                .hasMessage("values is required");
    }

    @Test
    void should_reject_when_oneSelectionIsMissing() {
        var request = new ProviderAlphaFeedRequest("odds_update", EVENT_ID,
                new ProviderAlphaOdds(new BigDecimal("2.0"), null, new BigDecimal("3.8")), null);

        assertThatThrownBy(() -> mapper.toStandardMessage(request))
                .isInstanceOf(InvalidFeedMessageException.class)
                .hasMessage("values.X is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "1.00", "0", "-2.5"})
    void should_reject_when_oddsValueIsNotGreaterThanOne(String oddsValue) {
        assertThatThrownBy(() -> mapper.toStandardMessage(odds("2.0", "3.1", oddsValue)))
                .isInstanceOf(InvalidFeedMessageException.class)
                .hasMessage("values.2 must be greater than 1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"10000", "10000.00"})
    void should_accept_when_oddsValueIsAtTheLimit(String oddsValue) {
        var message = mapper.toStandardMessage(odds("2.0", "3.1", oddsValue));

        assertThat(message).isInstanceOfSatisfying(OddsChangeMessage.class,
                odds -> assertThat(odds.getOdds()).containsEntry(Selection.AWAY, new BigDecimal(oddsValue)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"10000.01", "1e999999999"})
    void should_reject_when_oddsValueIsOverTheLimit(String oddsValue) {
        assertThatThrownBy(() -> mapper.toStandardMessage(odds("2.0", "3.1", oddsValue)))
                .isInstanceOf(InvalidFeedMessageException.class)
                .hasMessage("values.2 must be at most 10000");
    }

    private static ProviderAlphaFeedRequest odds(String home, String draw, String away) {
        return new ProviderAlphaFeedRequest("odds_update", EVENT_ID,
                new ProviderAlphaOdds(new BigDecimal(home), new BigDecimal(draw), new BigDecimal(away)),
                null);
    }

    private static ProviderAlphaFeedRequest settlement(String outcome) {
        return new ProviderAlphaFeedRequest("settlement", EVENT_ID, null, outcome);
    }
}
