package com.example.areachecker.web.dto;

import jakarta.validation.constraints.NotNull;

public record PointRequest(
        @NotNull Double x,
        @NotNull Double y,
        @NotNull Double r
) {}
