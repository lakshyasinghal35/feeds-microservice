package com.sporty.feeds.dto.request;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** ProviderBeta's odds. Any other field is ignored. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProviderBetaOdds {

    private BigDecimal home;

    private BigDecimal draw;

    private BigDecimal away;
}
