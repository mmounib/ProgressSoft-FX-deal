package com.progressoft.fxdeal.deal.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record DealImportRequest(
        @JsonProperty("deals")
        @NotEmpty(message = "At least one deal is required")
        List<@Valid DealRequest> deals
) {
}
