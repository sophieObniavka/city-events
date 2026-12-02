package com.cityevents.category.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record UpdateCategoryRequest(
        @NotBlank
        @Max(100)
        String name,
        String description,

        boolean active,

        Instant createdAt) {}