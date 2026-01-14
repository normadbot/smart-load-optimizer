package com.logistics.smart_load_optimizer.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record Order(
        @NotNull String id,
        @JsonProperty("payout_cents") @Min(0) long payoutCents,
        @JsonProperty("weight_lbs") @Min(1) int weightLbs,
        @JsonProperty("volume_cuft") @Min(1) int volumeCuft,
        @NotNull String origin,
        @NotNull String destination,
        @JsonProperty("pickup_date") @NotNull LocalDate pickupDate,
        @JsonProperty("delivery_date") @NotNull LocalDate deliveryDate,
        @JsonProperty("is_hazmat") boolean isHazmat
) {}