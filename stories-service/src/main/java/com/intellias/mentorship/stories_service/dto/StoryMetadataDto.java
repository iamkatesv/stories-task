package com.intellias.mentorship.stories_service.dto;

import java.time.Instant;

public record StoryMetadataDto(
    String id,
    String userId,
    Instant expiresAt,
    Long views
) { }