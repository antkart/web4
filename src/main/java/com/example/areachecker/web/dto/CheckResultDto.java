package com.example.areachecker.web.dto;

import java.time.Instant;

public record CheckResultDto(
        long id,
        double x,
        double y,
        double r,
        boolean hit,
        Instant createdAt,
        long execTimeMicros
) {}
