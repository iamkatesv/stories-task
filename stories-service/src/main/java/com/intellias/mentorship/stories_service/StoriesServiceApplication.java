package com.intellias.mentorship.stories_service;

import com.intellias.mentorship.stories_service.config.StoryTtlProperties;
import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableAdminServer
@EnableConfigurationProperties(StoryTtlProperties.class)
public class StoriesServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(StoriesServiceApplication.class, args);
  }

}
