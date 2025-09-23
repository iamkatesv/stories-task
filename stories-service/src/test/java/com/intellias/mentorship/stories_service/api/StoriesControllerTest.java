package com.intellias.mentorship.stories_service.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellias.mentorship.stories_service.entity.Story;
import com.intellias.mentorship.stories_service.service.StoryService;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class StoriesControllerTest {

  @Mock
  private StoryService storyService;

  @Mock
  private MongoTemplate mongoTemplate;

  @InjectMocks
  private StoriesController controller;

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller)
        .build();
  }

  private MockMultipartFile loadTestImage(String name) throws IOException {
    ClassPathResource res = new ClassPathResource("images/" + name);
    try (InputStream in = res.getInputStream()) {
      return new MockMultipartFile("image", res.getFilename(), "image/jpeg", in);
    }
  }

  @Test
  void shouldCreateStoryWithRealImage() throws Exception {
    MockMultipartFile file = loadTestImage("cat2.jpg");

    Story story = new Story();
    story.setId("story-123");
    story.setUserId("user-1");

    given(storyService.createStory(eq("user-1"), any(), any())).willReturn(story);

    mockMvc.perform(multipart("/stories/user-1")
            .file(file)
            .header("X-Request-Id", "req-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("story-123"))
        .andExpect(jsonPath("$.userId").value("user-1"));
  }

  @Test
  void shouldReturnStoryImageOnView() throws Exception {
    Story story = new Story();
    story.setId("story-456");
    story.setUserId("user-2");
    story.setImageFileId(new ObjectId());

    given(storyService.viewStory(eq("user-2"), eq("story-456"), any()))
        .willReturn(Optional.of(story));

    MockMultipartFile testFile = loadTestImage("cat1.jpeg");
    byte[] imageBytes = testFile.getBytes();

    GridFSBucket bucket = mock(GridFSBucket.class);
    doAnswer(inv -> {
      ByteArrayOutputStream out = inv.getArgument(1);
      out.write(imageBytes);
      return null;
    }).when(bucket)
        .downloadToStream(eq(story.getImageFileId()), any(ByteArrayOutputStream.class));

    try (MockedStatic<GridFSBuckets> mocked = mockStatic(GridFSBuckets.class)) {
      mocked.when(() -> GridFSBuckets.create(any()))
          .thenReturn(bucket);

      mockMvc.perform(post("/stories/user-2/story-456/view")
              .header("X-Request-Id", "req-2"))
          .andExpect(status().isOk())
          .andExpect(content().contentType(MediaType.IMAGE_JPEG))
          .andExpect(content().bytes(imageBytes));
    }
  }

  @Test
  void shouldReturnNotFoundWhenStoryMissingOnView() throws Exception {
    given(storyService.viewStory(eq("user-3"), eq("story-999"), any()))
        .willReturn(Optional.empty());

    mockMvc.perform(post("/stories/user-3/story-999/view"))
        .andExpect(status().isNotFound());
  }

  @Test
  void shouldReturnActiveStories() throws Exception {
    Story story = new Story();
    story.setId("story-789");
    story.setUserId("user-4");
    story.setExpiresAt(Instant.now()
        .plusSeconds(60));
    story.setViews(5);

    given(storyService.getAllActiveStoriesForUser(eq("user-4"), any()))
        .willReturn(List.of(story));

    mockMvc.perform(get("/stories/user-4/stories")
            .header("X-Request-Id", "req-3"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("story-789"))
        .andExpect(jsonPath("$[0].userId").value("user-4"))
        .andExpect(jsonPath("$[0].views").value(5));
  }
}