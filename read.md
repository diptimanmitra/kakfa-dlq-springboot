# Spring Boot Kafka Dead Letter Queue (DLQ) POC

## Overview
This project demonstrates how to implement a **Dead Letter Queue** pattern in a Spring Boot microservice that consumes messages from Apache Kafka.
It ensures that invalid events are isolated from the main processing pipeline, stored safely for later investigation or reprocessing, and monitored with metrics and notifications.

## Features
- **Kafka Consumer** for `order.updates` topic.
- **Business Rule:** If `status = "RESULTED"` and `data` is `null` or blank, mark as invalid.
- **DLQ publishing** to `order.updates.dlq` topic with detailed error context.
- **DLQEnvelope** contains original Kafka metadata, message payload, and error description.
- **Prometheus Metrics**: Custom `order_ms_dlq_events_total` counter plus Kafka consumer metrics.
- **Notifications**: Optional email alerts via MailHog and Slack webhook integration.
- **Local Development Environment** using Docker Compose:
  - Kafka + Zookeeper
  - MailHog (SMTP test server)
  - Prometheus (metrics scraping)


## Prerequisites
- Java 17 or 21
- Docker Desktop
- Gradle or IntelliJ IDEA

## Running Locally
1. **Start infrastructure:**
   docker compose up -d
2. **Run the Spring Boot app:**
   ./gradlew bootRun
3. **Send test events:**
   curl -X POST “http://localhost:8080/test/ok?id=1"
   curl -X POST “http://localhost:8080/test/bad?id=2”
4. **Inspect DLQ messages:**
   docker exec -it kafka kafka-console-consumer
   –bootstrap-server localhost:9092
   –topic order.updates.dlq –from-beginning

## Monitoring
- **Prometheus UI:** [http://localhost:9090](http://localhost:9090)
- **MailHog UI:** [http://localhost:8025](http://localhost:8025)
- **Spring Actuator Metrics:** [http://localhost:8080/actuator/prometheus](http://localhost:8080/actuator/prometheus)

## Purpose
This POC is a hands-on template for implementing DLQ handling in event-driven microservices, improving fault tolerance, observability, and operational control when handling bad or malformed messages.







