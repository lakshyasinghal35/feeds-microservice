package com.sporty.feeds.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** ProviderAlpha's odds. {@code 1} is home, {@code X} is draw, {@code 2} is away. Any other field is ignored. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProviderAlphaOdds {

    @JsonProperty("1")
    private BigDecimal home;

    @JsonProperty("X")
    private BigDecimal draw;

    @JsonProperty("2")
    private BigDecimal away;
}
