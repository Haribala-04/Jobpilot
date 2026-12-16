package com.jobpilot.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class CommonDtos {
    private CommonDtos() {}

    public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}

    public record MessageDto(String message, String resetToken) {
        public static MessageDto of(String message) { return new MessageDto(message, null); }
    }

    public record CountDto(long count) {}

    public record ErrorResponse(Instant timestamp, int status, String error, String message, String path,
                                Map<String, String> fieldErrors) {}
}
