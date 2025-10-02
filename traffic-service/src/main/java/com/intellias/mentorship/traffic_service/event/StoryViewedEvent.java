package com.intellias.mentorship.traffic_service.event;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StoryViewedEvent {
  private String userId;
  private String storyId;
  private Instant viewedAt;
}
