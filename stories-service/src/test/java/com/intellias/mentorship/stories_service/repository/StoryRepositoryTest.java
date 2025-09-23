package com.intellias.mentorship.stories_service.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.intellias.mentorship.stories_service.entity.Story;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataMongoTest
@Testcontainers
class StoryRepositoryTest {

  @Container
  static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");

  @Autowired
  private StoryRepository storyRepository;

  @Test
  void shouldSaveAndFindStory() {
    Story story = new Story();
    story.setUserId("user-1");
    story.setExpiresAt(Instant.now()
        .plusSeconds(300));
    story.setViews(0);

    Story saved = storyRepository.save(story);

    Optional<Story> found = storyRepository.findById(saved.getId());
    assertThat(found).isPresent();
  }
}
