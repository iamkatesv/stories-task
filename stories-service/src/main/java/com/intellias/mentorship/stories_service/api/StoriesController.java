package com.intellias.mentorship.stories_service.api;

import com.intellias.mentorship.stories_service.dto.StoryMetadataDto;
import com.intellias.mentorship.stories_service.entity.Story;
import com.intellias.mentorship.stories_service.service.StoryService;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequestMapping("/stories")
@RequiredArgsConstructor
public class StoriesController {

  private final StoryService storyService;
  private final MongoTemplate mongoTemplate;

  @PostMapping(value = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Story> create(@PathVariable String userId,
      @RequestParam(value = "image") MultipartFile image,
      @RequestHeader(value = "X-Request-Id", required = false) String requestId) throws IOException {
    Story story = storyService.createStory(userId, image, requestId);
    log.info("event=createStory requestId={} userId={} storyId={}", requestId, userId, story.getId());
    return ResponseEntity.ok(story);
  }

  @PostMapping("/{userId}/{storyId}/view")
  public ResponseEntity<byte[]> viewStory(@PathVariable String userId,
      @PathVariable String storyId,
      @RequestHeader(value = "X-Request-Id", required = false) String requestId) {
    Story story = storyService.viewStory(userId, storyId, requestId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    GridFSBucket bucket = GridFSBuckets.create(mongoTemplate.getDb());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    bucket.downloadToStream(story.getImageFileId(), out);

    return ResponseEntity.ok()
        .contentType(MediaType.IMAGE_JPEG)
        .body(out.toByteArray());
  }

  @GetMapping("/{userId}/stories")
  public List<StoryMetadataDto> getAllUserStories(@PathVariable String userId,
      @RequestHeader(value = "X-Request-Id", required = false) String requestId) {
    return storyService.getAllActiveStoriesForUser(userId, requestId)
        .stream()
        .map(story -> new StoryMetadataDto(
            story.getId(),
            story.getUserId(),
            story.getExpiresAt(),
            story.getViews()
        ))
        .toList();
  }
}
