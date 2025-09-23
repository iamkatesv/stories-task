package com.intellias.mentorship.stories_service.entity;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "stories")
@CompoundIndex(name = "user_expire_idx", def = "{'userId': 1, 'expiresAt': 1}")
public class Story {

  @Id
  private String id;
  private String userId;

  private ObjectId imageFileId;

  private Instant createdAt;
  @Indexed(name = "expires_at_ttl_idx", expireAfter = "0s")
  private Instant expiresAt;
  private long views;
}

