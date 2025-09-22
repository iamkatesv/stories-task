# Stories task 

## Stories-service
A Spring Boot microservice for uploading and viewing **stories**.      
## Tech Stack
- Java 21 + Spring Boot
- MongoDB
- Docker & Docker Compose
- Swagger / OpenAPI
- JUnit & Spring Boot Test

## Prerequisites
Install:
- Git
- Docker and Docker Compose
- Java 21 and Maven (only if you want to build locally outside Docker)

## Clone the Repository
```bash
 git clone https://github.com/iamkatesv/product-inventory.git
 cd product-inventory
```
---
## Build the Project
```bash
./gradlew build
```
--- 
## Run with Docker Compose
The project includes a `docker-compose.yml` file that runs **MongoDB** and the **Spring Boot microservice** together.

```bash
docker-compose up --build
```
## After startup:

Inventory Service → http://localhost:8089    
MongoDB → mongodb://localhost:27017/inventorydb

MongoDB data is persisted in a Docker volume (mongo_data).

## Swagger / OpenAPI
Swagger UI is available after the service starts:

Swagger UI → http://localhost:8089/swagger-ui.html    
OpenAPI JSON → http://localhost:8089/v3/api-docs
## Example API Calls Create a Product

    curl -X POST http://localhost:8089/products \    
    -H "Content-Type: application/json" \    
    -d '{    
    "name": "Laptop X120",    
    "description": "13-inch ultrabook",    
    "sku": "LTX120-BLK",    
    "category": "Electronics",    
    "unit": "pcs"    
    }'

