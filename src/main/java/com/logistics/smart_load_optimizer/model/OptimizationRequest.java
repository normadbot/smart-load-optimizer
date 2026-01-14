package com.logistics.smart_load_optimizer.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OptimizationRequest(
        @Valid @NotNull Truck truck,
        @Valid @NotNull List<Order> orders
) {}