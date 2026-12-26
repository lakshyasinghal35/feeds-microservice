package com.sporty.feeds.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Holds either message type: {@code odds} is set for odds, {@code result} for settlements. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
//TODO: How are we checking if one of the fields is set out of odds or result. We need to validate that at least one of them is set.
public class ProviderBetaFeedRequest {

    @NotBlank(message = "type is required")
    private String type;

    @JsonProperty("event_id")
    @NotBlank(message = "event_id is required")
    private String eventId;

    private Map<String, BigDecimal> odds;

    private String result;
}
