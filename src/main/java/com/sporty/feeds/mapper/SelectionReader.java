package com.sporty.feeds.mapper;

import com.sporty.feeds.domain.FeedLimits;
import com.sporty.feeds.domain.Selection;
import com.sporty.feeds.exception.InvalidFeedMessageException;
import java.math.BigDecimal;
import java.util.Map;

/** Reads odds and outcomes that use a provider's own names for home, draw and away. */
final class SelectionReader {

    private final String home;
    private final String draw;
    private final String away;

    SelectionReader(String home, String draw, String away) {
        this.home = home;
        this.draw = draw;
        this.away = away;
    }

    Map<Selection, BigDecimal> readOdds(String field, BigDecimal homeOdds, BigDecimal drawOdds, BigDecimal awayOdds) {
        return Map.of(
                Selection.HOME, requireValidOdds(field, home, homeOdds),
                Selection.DRAW, requireValidOdds(field, draw, drawOdds),
                Selection.AWAY, requireValidOdds(field, away, awayOdds));
    }

    Selection readOutcome(String field, String outcome) {
        if (home.equals(outcome)) {
            return Selection.HOME;
        }
        if (draw.equals(outcome)) {
            return Selection.DRAW;
        }
        if (away.equals(outcome)) {
            return Selection.AWAY;
        }
        throw new InvalidFeedMessageException("%s must be one of %s, %s, %s".formatted(field, home, draw, away));
    }

    private static BigDecimal requireValidOdds(String field, String name, BigDecimal oddsValue) {
        if (oddsValue == null) {
            throw new InvalidFeedMessageException("%s.%s is required".formatted(field, name));
        }
        if (oddsValue.compareTo(BigDecimal.ONE) <= 0) {
            throw new InvalidFeedMessageException("%s.%s must be greater than 1".formatted(field, name));
        }
        if (oddsValue.compareTo(FeedLimits.MAX_ODDS) > 0) {
            throw new InvalidFeedMessageException(
                    "%s.%s must be at most %s".formatted(field, name, FeedLimits.MAX_ODDS));
        }
        return oddsValue;
    }
}
