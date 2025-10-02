package com.intellias.mentorship.stories_service.service;

import com.intellias.mentorship.stories_service.config.StoryTtlProperties;
import com.intellias.mentorship.stories_service.entity.Story;
import com.intellias.mentorship.stories_service.repository.StoryRepository;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import io.micrometer.core.instrument.MeterRegistry;
import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.slf4j.MDC;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoryService {

  private final StoryTtlProperties storyTtlProperties;
  private final StoryRepository storyRepository;
  private final MeterRegistry meterRegistry;
  private final MongoTemplate mongoTemplate;
  private final Clock clock;

  public Story createStory(String userId, MultipartFile image, String requestId) throws IOException {
    Instant now = Instant.now();
    ObjectId fileId = null;

    if (image != null && !image.isEmpty()) {
      GridFSBucket bucket = GridFSBuckets.create(mongoTemplate.getDb());
      try (InputStream in = image.getInputStream()) {
        fileId = bucket.uploadFromStream(image.getOriginalFilename(), in);
      }
    }
    var story = Story.builder()
        .userId(userId)
        .imageFileId(fileId)
        .createdAt(now)
        .expiresAt(now.plus(Duration.ofMinutes(storyTtlProperties.getMinutes())))
        .views(0)
        .build();
    var savedStory = storyRepository.save(story);
    meterRegistry.counter("stories.created", "userId", userId)
        .increment();
    meterRegistry.timer("stories.create.latency")
        .record(Duration.between(now, Instant.now(clock)));
    try {
      MDC.put("requestId", requestId);
      MDC.put("userId", userId);
      MDC.put("storyId", savedStory.getId());

      log.info("event=viewStory status=success");
    } finally {
      MDC.clear();
    }
    return savedStory;
  }

  public Optional<Story> viewStory(String userId, String storyId, String requestId) {
    Instant start = Instant.now(clock);

    Update update = new Update().inc("views", 1);
    Query query = Query.query(
        Criteria.where("_id")
            .is(storyId)
            .and("userId")
            .is(userId)
            .and("expiresAt")
            .gt(start)
    );

    var result = mongoTemplate.findAndModify(
        query,
        update,
        FindAndModifyOptions.options().returnNew(true),
        Story.class
    );

    if (result != null) {
      meterRegistry.counter("stories.viewed", "userId", userId).increment();
      meterRegistry.timer("stories.view.latency").record(Duration.between(start, Instant.now(clock)));

      try {
        MDC.put("requestId", requestId);
        MDC.put("userId", userId);
        MDC.put("storyId", storyId);
        log.info("event=viewStory status=success");
      } finally {
        MDC.clear();
      }

      return Optional.of(result);
    } else {
      return Optional.empty();
    }
  }

  public List<Story> getAllActiveStoriesForUser(String userId, String requestId) {
    Instant start = Instant.now(clock);
    var allActiveStories = storyRepository.findByUserIdAndExpiresAtAfter(userId, start);
    meterRegistry.counter("stories.retrieved", "userId", userId)
        .increment();
    meterRegistry.timer("stories.retrieved.latency")
        .record(Duration.between(start, Instant.now(clock)));

    try {
      MDC.put("requestId", requestId);
      MDC.put("userId", userId);

      log.info("event=retrieveStories status=success");
    } finally {
      MDC.clear();
    }
    return allActiveStories;
  }
}
