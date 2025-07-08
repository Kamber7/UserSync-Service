package ru.shift.userimporter.api.error;

import lombok.Builder;

@Builder
public record ErrorResponse(String message) {}