package com.logistics.smart_load_optimizer.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record Truck(
        @NotNull String id,
        @JsonProperty("max_weight_lbs") @Min(1) int maxWeightLbs,
        @JsonProperty("max_volume_cuft") @Min(1) int maxVolumeCuft
) {}