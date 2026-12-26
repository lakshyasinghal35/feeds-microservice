package com.sporty.feeds.domain;

import java.math.BigDecimal;

/** The largest values accepted from a provider. */
public final class FeedLimits {

    public static final int MAX_EVENT_ID_LENGTH = 100;
    public static final BigDecimal MAX_ODDS = BigDecimal.valueOf(10_000);

    private FeedLimits() {
    }
}
