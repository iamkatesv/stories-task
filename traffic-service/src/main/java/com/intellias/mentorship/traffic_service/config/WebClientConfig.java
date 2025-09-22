package com.intellias.mentorship.traffic_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
  private final TrafficProperties props;

  public WebClientConfig(TrafficProperties props) {
    this.props = props;
  }

  @Bean
  public WebClient webClient() {
    return WebClient.builder()
        .baseUrl(props.getBaseUrl())
        .build();
  }
}