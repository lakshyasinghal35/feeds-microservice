package com.sporty.feeds.mapper;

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

    Map<Selection, BigDecimal> readOdds(String field, Map<String, BigDecimal> odds) {
        if (odds == null) {
            throw new InvalidFeedMessageException("%s is required".formatted(field));
        }
        return Map.of(
                Selection.HOME, readOddsValue(field, home, odds),
                Selection.DRAW, readOddsValue(field, draw, odds),
                Selection.AWAY, readOddsValue(field, away, odds));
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

    private static BigDecimal readOddsValue(String field, String name, Map<String, BigDecimal> odds) {
        BigDecimal oddsValue = odds.get(name);
        if (oddsValue == null) {
            throw new InvalidFeedMessageException("%s.%s is required".formatted(field, name));
        }
        if (oddsValue.compareTo(BigDecimal.ONE) <= 0) {
            throw new InvalidFeedMessageException("%s.%s must be greater than 1".formatted(field, name));
        }
        return oddsValue;
    }
}
