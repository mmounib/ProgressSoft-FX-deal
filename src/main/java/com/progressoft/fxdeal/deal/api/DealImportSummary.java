package com.progressoft.fxdeal.deal.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record DealImportSummary(
        @JsonProperty("total") int total,
        @JsonProperty("accepted") int accepted,
        @JsonProperty("duplicates") int duplicates,
        @JsonProperty("failed") int failed,
        @JsonProperty("results") List<DealProcessingResult> results
) {
}
