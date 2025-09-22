package com.intellias.mentorship.stories_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "story.ttl")
public class StoryTtlProperties {

  private int minutes = 5;
}
