package com.intellias.mentorship.stories_service.repository;

import com.intellias.mentorship.stories_service.entity.Story;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface StoryRepository extends MongoRepository<Story, String> {

  List<Story> findByUserIdAndExpiresAtAfter(String userId, Instant now);

  Optional<Story> findByIdAndExpiresAtAfter(String id, Instant now);

}
