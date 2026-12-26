package com.sporty.feeds.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sporty.feeds.domain.FeedLimits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Holds either message type: {@code values} is set for odds, {@code outcome} for settlements. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProviderAlphaFeedRequest {

    @JsonProperty("msg_type")
    @NotBlank(message = "msg_type is required")
    private String messageType;

    @JsonProperty("event_id")
    @NotBlank(message = "event_id is required")
    @Size(max = FeedLimits.MAX_EVENT_ID_LENGTH, message = "event_id must be at most {max} characters")
    private String eventId;

    private ProviderAlphaOdds values;

    private String outcome;
}
