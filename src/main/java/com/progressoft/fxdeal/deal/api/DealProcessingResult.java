package com.progressoft.fxdeal.deal.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DealProcessingResult(
        @JsonProperty("dealUniqueId") String dealUniqueId,
        @JsonProperty("status") DealProcessingStatus status,
        @JsonProperty("message") String message
) {
}
