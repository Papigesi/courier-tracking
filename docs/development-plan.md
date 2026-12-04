# Development Plan

This document retrospectively summarizes the development process and AI assistance used throughout the project.

## Requirements Analysis and Technology Selection

Review the case study requirements and identify the core functionality. 
Explore similar GitHub repositories for reference. Select Java, Spring Boot, and MySQL and design a layered monolithic architecture.
The initial architecture and technology choices were made independently.

## Database Design

Initially, designed the database tables for couriers and stores.
After that location history and store visitation tables was added due to necessity
Define relationships, foreign keys, unique constraints, and indexes to support efficient queries and data integrity.

AI assistance was used to review the database design and prepare initial SQL scripts.

## Courier Location Processing

Implement REST endpoints for courier registration, location ingestion, and total distance queries. 
Use the Haversine formula through the Strategy Pattern. Handle duplicate locations and out-of-order distance correction.

AI assistance was used for code review, debugging and evaluating edge cases.

## Transaction and Concurrency Management

Ensure consistent location processing through transactions, pessimistic locking and database-level duplicate prevention.
Transaction boundaries was decided.

AI assistance was used to evaluate concurrency scenarios, locking strategies (pessimistic or optimistic). 
It was also used for checking transaction boundaries in order to ensure rollback/commit consistency.

## Store Visitation and Event Handling

Implement store entrance detection within a 100-meter radius and the 60-second reentry rule. 
Use using the Observer Pattern
Use Spring application events and listeners to apply the Observer Pattern and perform visitation logging after a successful commit.

AI assistance was used in the coding and review event handling processes via Spring event module and controlling transaction-aware listener behavior.

## Testing and Validation

Develop unit and controller tests using JUnit, Mockito, and MockMvc. Perform manual API testing using Postman against the Dockerized application.

AI assistance was used to identify test scenarios and prepare tests.

## Deployment and Documentation

Containerize the application and database using Docker and Docker Compose. 
Provide interactive API documentation through Swagger UI, prepare architecture and database diagrams, and document setup and testing instructions.

AI assistance was used for Docker configuration and technical documentation.

## Known Limitations and Future Improvements

Historical store visits are not fully reconciled when out-of-order locations arrive. 
Future improvements include historical visitation reconciliation, spatial indexing and additional concurrency and integration tests.
