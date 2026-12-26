package com.sporty.feeds.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Map;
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
    private String eventId;

    private Map<String, BigDecimal> values;

    private String outcome;
}
