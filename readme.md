# Stories Mini-Platform (MongoDB Edition)
## Overview
This project demonstrates a mini social-media-like Stories platform built on Spring Boot and MongoDB.

It consists of three services:

- MongoDB → Stores stories and images (via GridFS).
- stories-service → REST API to create, view, and fetch active stories.
- traffic-service → Load generator simulating users creating & viewing stories.

Stories expire automatically using MongoDB TTL indexes.

## 🛠️ Tech Stack
- Spring Boot 3
- MongoDB 6.0 with GridFS 
- Docker Compose for orchestration 
- Spring WebFlux + WebClient in traffic-service 
- Spring Boot Actuator for observability

## ⚙️ Setup & Run
Prerequisites 
- Docker & Docker Compose installed 
- Java 21 + Gradle (if building locally)

```bash
./gradlew :stories-service:bootJar :traffic-service:bootJar
docker compose up --build
```

## Services
- MongoDB → localhost:27017 (DB: storiesdb)
- stories-service → http://localhost:8089
- traffic-service → auto-generates traffic logs

## Traffic Simulation
traffic-service continuously creates and views stories at configurable rate.

### Environment variables:

- TRAFFIC_BASEURL=http://stories-service:8089
- TRAFFIC_RPS=5       # requests per second
- TRAFFIC_USERS=10    # number of simulated users

Logs show created and viewed stories:
```
INFO Created story storyId=68d103c7b8e2844d8659ab9f userId=user-2 file=dog1.jpg
INFO Viewed story storyId=68d103c7b8e2844d8659ab9f userId=user-2 status=200 OK
```

## Auto-Expiry with TTL
Each story has an expiresAt timestamp.

A TTL index is created on expiresAt.

MongoDB’s TTL monitor automatically deletes expired stories (~60s delay).

Reads also filter by expiresAt > now to ensure only active stories are returned.

## 🕵️ Why MongoDB?

Denormalized JSON → Each story (metadata + file reference) is a single document.

TTL cleanup → Automatic expiry without extra code.

Atomic counters → $inc for view count is safe and fast.

Schema agility → Easy to add new fields (captions, tags, reactions).

Indexing → User queries use compound index on (userId, expiresAt).

## ✅ Acceptance Criteria

docker compose up --build starts all 3 services.

Traffic logs show stories being created/viewed.

```POST /stories/{userId}``` → creates story.

```POST /stories/{userId}/{storyId}/view``` → increments views.

```GET /stories/{userId}/stories``` → returns only non-expired stories.

TTL works with configurable STORY_TTL_MINUTES (default 5).

Unit tests ≥ 60% coverage (models/repos/services).

## 📊 Observability

Structured logs with requestId, userId, storyId.

Basic counters and timers via Spring Boot Actuator.
