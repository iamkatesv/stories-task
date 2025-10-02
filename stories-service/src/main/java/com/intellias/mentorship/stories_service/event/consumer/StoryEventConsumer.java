package com.intellias.mentorship.stories_service.event.consumer;

import com.intellias.mentorship.stories_service.entity.Story;
import com.intellias.mentorship.stories_service.event.StoryViewedEvent;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoryEventConsumer {

  private final MongoTemplate mongoTemplate;

  @KafkaListener(topics = "story-viewed", groupId = "stories-service")
  public void handleStoryViewed(StoryViewedEvent event) {
    Query query = Query.query(
        Criteria.where("_id")
            .is(event.getStoryId())
            .and("userId")
            .is(event.getUserId())
            .and("expiresAt")
            .gt(Instant.now())
    );

    Update update = new Update().inc("views", 1);
    var result = mongoTemplate.updateFirst(query, update, Story.class);

    if (result.getModifiedCount() == 0) {
      log.warn("event=storyViewed status=not_found userId={} storyId={}", event.getUserId(), event.getStoryId());
    } else {
      log.info("event=storyViewed status=success userId={} storyId={}", event.getUserId(), event.getStoryId());
    }
  }
}
