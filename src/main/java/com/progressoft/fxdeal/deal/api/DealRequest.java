package com.progressoft.fxdeal.deal.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public record DealRequest(
        @JsonProperty("dealUniqueId")
        @NotBlank(message = "dealUniqueId is required")
        @Size(max = 64, message = "dealUniqueId must be <= 64 characters")
        String dealUniqueId,

        @JsonProperty("fromCurrencyIso")
        @NotBlank(message = "fromCurrencyIso is required")
        @Pattern(regexp = "^[A-Z]{3}$", message = "fromCurrencyIso must be ISO-4217 uppercase code")
        String fromCurrencyIso,

        @JsonProperty("toCurrencyIso")
        @NotBlank(message = "toCurrencyIso is required")
        @Pattern(regexp = "^[A-Z]{3}$", message = "toCurrencyIso must be ISO-4217 uppercase code")
        String toCurrencyIso,

        @JsonProperty("dealTimestamp")
        @NotNull(message = "dealTimestamp is required")
        Instant dealTimestamp,

        @JsonProperty("amount")
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.0001", inclusive = true, message = "amount must be positive")
        BigDecimal amount
) {
}
