package com.intellias.mentorship.traffic_service.util;

import java.util.List;
import java.util.Random;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class ImagePool {

  private final List<String> images = List.of(
      "images/photo_2025-09-22 09.33.49.jpeg",
      "images/photo_2025-09-22 09.34.06.jpeg",
      "images/photo_2025-09-22 09.34.09.jpeg",
      "images/photo_2025-09-22 09.34.11.jpeg"
  );

  private final Random random = new Random();

  public Resource randomImage() {
    String path = images.get(random.nextInt(images.size()));
    return new ClassPathResource(path);
  }
}