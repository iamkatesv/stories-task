package com.intellias.mentorship.traffic_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "traffic")
public class TrafficProperties {

  private String baseUrl = "http://stories-service:8080";
  private int rps = 5;
  private int users = 10;

  public String getBaseUrl() { return baseUrl; }
  public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

  public int getRps() { return rps; }
  public void setRps(int rps) { this.rps = rps; }

  public int getUsers() { return users; }
  public void setUsers(int users) { this.users = users; }
}