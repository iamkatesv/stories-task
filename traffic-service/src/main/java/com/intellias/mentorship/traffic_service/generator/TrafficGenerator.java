package com.intellias.mentorship.traffic_service.generator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellias.mentorship.traffic_service.config.TrafficProperties;
import com.intellias.mentorship.traffic_service.util.ImagePool;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
public class TrafficGenerator {

  private final WebClient webClient;
  private final TrafficProperties properties;
  private final ImagePool imagePool;
  private final ObjectMapper objectMapper;
  private final Random random = new Random();
  private final ConcurrentMap<String, Set<String>> activeStories = new ConcurrentHashMap<>();
  private ScheduledExecutorService executor;

  public TrafficGenerator(WebClient webClient,
      TrafficProperties properties,
      ObjectMapper objectMapper,
      ImagePool imagePool) {
    this.webClient = webClient;
    this.properties = properties;
    this.objectMapper = objectMapper;
    this.imagePool = imagePool;
  }

  ConcurrentMap<String, Set<String>> getActiveStories() {
    return activeStories;
  }


  @PostConstruct
  public void startTraffic() {
    int rps = properties.getRps();
    long delayMillis = Math.max(1, 1000L / rps);

    log.info("Starting traffic generator: {} RPS across {} users, target={}",
        rps, properties.getUsers(), properties.getBaseUrl());

    executor = Executors.newSingleThreadScheduledExecutor();
    executor.scheduleAtFixedRate(this::generateRequest, 0, delayMillis, TimeUnit.MILLISECONDS);
  }

  @PreDestroy
  public void shutdown() {
    if (executor != null) {
      executor.shutdown();
      try {
        if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
          executor.shutdownNow();
        }
      } catch (InterruptedException e) {
        executor.shutdownNow();
        Thread.currentThread()
            .interrupt();
      }
      log.info("Traffic generator stopped");
    }
  }

  void generateRequest() {
    try {
      if (random.nextBoolean() || activeStories.isEmpty()) {
        createStory();
      } else {
        viewStory();
      }
    } catch (Exception e) {
      log.error("Traffic generation error", e);
    }
  }

  void createStory() {
    String userId = "user-" + random.nextInt(properties.getUsers());

    Resource image = imagePool.randomImage();
    MultipartBodyBuilder builder = new MultipartBodyBuilder();
    builder.part("image", image)
        .contentType(MediaType.IMAGE_JPEG)
        .filename(image.getFilename());

    builder.part("description", "Story at " + Instant.now());

    webClient.post()
        .uri("/stories/{userId}", userId)
        .contentType(MediaType.MULTIPART_FORM_DATA)
        .body(BodyInserters.fromMultipartData(builder.build()))
        .retrieve()
        .bodyToMono(String.class)
        .doOnNext(json -> {
          try {
            JsonNode node = objectMapper.readTree(json);
            String storyId = node.get("id")
                .asText();
            activeStories.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet())
                .add(storyId);
            log.info("Created story storyId={} userId={} file={}", storyId, userId, image.getFilename());
          } catch (IOException e) {
            log.error("Failed to parse createStory response: {}", json, e);
          }
        })
        .subscribe();

  }

  private void viewStory() {
    if (activeStories.isEmpty()) {
      return;
    }

    List<String> userIds = new ArrayList<>(activeStories.keySet());
    String userId = userIds.get(random.nextInt(userIds.size()));

    Set<String> stories = activeStories.get(userId);
    if (stories == null || stories.isEmpty()) {
      return;
    }

    List<String> storyList = new ArrayList<>(stories);
    String storyId = storyList.get(random.nextInt(storyList.size()));

    webClient.post()
        .uri("/stories/{userId}/{storyId}/view", userId, storyId)
        .retrieve()
        .toBodilessEntity()
        .doOnSuccess(resp -> log.info("Viewed story storyId={} userId={} status={}",
            storyId, userId, resp.getStatusCode()))
        .subscribe();
  }

}