package com.sporty.feeds.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sporty.feeds.domain.FeedLimits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
    @Size(max = FeedLimits.MAX_EVENT_ID_LENGTH, message = "event_id must be at most {max} characters")
    private String eventId;

    private ProviderBetaOdds odds;

    private String result;
}
