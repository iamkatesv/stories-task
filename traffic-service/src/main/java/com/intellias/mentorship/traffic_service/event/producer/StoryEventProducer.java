package com.intellias.mentorship.traffic_service.event.producer;

import com.intellias.mentorship.traffic_service.event.StoryViewedEvent;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StoryEventProducer {

  private final KafkaTemplate<String, StoryViewedEvent> kafkaTemplate;

  public void sendStoryViewed(String userId, String storyId) {
    StoryViewedEvent event = new StoryViewedEvent(userId, storyId, Instant.now());
    kafkaTemplate.send("story-viewed", userId, event);
  }
}
