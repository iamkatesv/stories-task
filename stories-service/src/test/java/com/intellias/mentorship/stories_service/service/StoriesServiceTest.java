package com.intellias.mentorship.stories_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.intellias.mentorship.stories_service.config.StoryTtlProperties;
import com.intellias.mentorship.stories_service.config.TimeConfig;
import com.intellias.mentorship.stories_service.entity.Story;
import com.intellias.mentorship.stories_service.repository.StoryRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

@Import(TimeConfig.class)
@ExtendWith(MockitoExtension.class)
class StoriesServiceTest {

  @Mock
  StoryRepository storyRepository;

  @Mock
  MeterRegistry meterRegistry;

  @Mock
  MongoTemplate mongoTemplate;

  @Mock
  Counter counter;

  @Mock
  Timer timer;

  @Spy
  Clock clock = Clock.systemUTC();

  @Mock
  StoryTtlProperties ttlProperties;

  @InjectMocks
  StoryService storyService;

  @BeforeEach
  void setup() {
    ttlProperties.setMinutes(5);
  }

  @Test
  void createStory_withNullImage_setsFileIdNull() throws Exception {
    given(meterRegistry.counter(anyString(), anyString(), anyString())).willReturn(counter);
    given(meterRegistry.timer(anyString())).willReturn(timer);
    Story saved = Story.builder()
        .id("story-1")
        .userId("user-1")
        .expiresAt(Instant.now()
            .plusSeconds(300))
        .views(0)
        .build();

    given(storyRepository.save(any())).willReturn(saved);

    Story result = storyService.createStory("user-1", null, "req-1");

    assertThat(result.getImageFileId()).isNull();
  }

  @Test
  void createStory_withEmptyImage_setsFileIdNull() throws Exception {
    given(meterRegistry.counter(anyString(), anyString(), anyString())).willReturn(counter);
    given(meterRegistry.timer(anyString())).willReturn(timer);
    MultipartFile emptyFile = new MockMultipartFile("image", new byte[0]);
    Story saved = Story.builder()
        .id("story-2")
        .userId("user-1")
        .build();

    given(storyRepository.save(any())).willReturn(saved);

    Story result = storyService.createStory("user-1", emptyFile, "req-2");

    assertThat(result.getImageFileId()).isNull();
  }

  @Test
  void viewStory_notFound_returnsEmptyOptional() {
    given(storyRepository.findByIdAndExpiresAtAfter(anyString(), any()))
        .willReturn(Optional.empty());

    Optional<Story> result = storyService.viewStory("user-1", "story-99", "req-3");

    assertThat(result).isEmpty();
  }

  @Test
  void getAllActiveStories_returnsList() {
    given(meterRegistry.counter(anyString(), anyString(), anyString())).willReturn(counter);
    given(meterRegistry.timer(anyString())).willReturn(timer);
    Story story = Story.builder()
        .id("story-3")
        .userId("user-2")
        .views(1)
        .expiresAt(Instant.now(clock)
            .plusSeconds(60))
        .build();

    given(storyRepository.findByUserIdAndExpiresAtAfter(eq("user-2"), any()))
        .willReturn(List.of(story));

    List<Story> result = storyService.getAllActiveStoriesForUser("user-2", "req-4");

    assertThat(result).hasSize(1)
        .first()
        .extracting(Story::getId)
        .isEqualTo("story-3");
  }

  @Test
  void viewStory_found_shouldIncrementViewsAndReturnSavedStory() {
    // given
    Story story = Story.builder()
        .id("story-123")
        .userId("user-1")
        .views(0)
        .expiresAt(Instant.now(clock).plusSeconds(60))
        .build();

    Story updated = Story.builder()
        .id("story-123")
        .userId("user-1")
        .views(1) // incremented
        .expiresAt(story.getExpiresAt())
        .build();

    given(storyRepository.findByIdAndExpiresAtAfter(eq("story-123"), any()))
        .willReturn(Optional.of(story));
    given(storyRepository.save(any())).willReturn(updated);
    given(meterRegistry.counter(anyString(), anyString(), anyString())).willReturn(counter);
    given(meterRegistry.timer(anyString())).willReturn(timer);

    // when
    Optional<Story> result = storyService.viewStory("user-1", "story-123", "req-123");

    // then
    assertThat(result).isPresent();
    assertThat(result.get().getViews()).isEqualTo(1);

    // verify repository interactions
    verify(storyRepository).findByIdAndExpiresAtAfter(eq("story-123"), any());
    verify(storyRepository).save(argThat(s -> s.getViews() == 1));

    // verify metrics were touched
    verify(counter).increment();
    verify(timer).record(any(Duration.class));
  }
}

