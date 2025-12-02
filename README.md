# Fraud Detection Pipeline

**Fraud Detection Pipeline** is a Spring Boot application designed to detect potentially fraudulent transactions in near real-time. The system validates each transaction using multiple rules and leverages caching and database indexes to optimize performance and ensure consistency.

1. **Clone the repository**
```bash
git clone https://github.com/gerganovalexander/fraud-pipeline.git
cd fraud-pipeline
```
2. **Build the project**
```bash
mvn clean install -U
```
3. **Start application and database**
```bash
docker-compose up --build
```
### Running the Containers
This will start two containers:
- **PostgreSQL database**
- **Fraud pipeline application**

### API Testing / Demonstration

- Import the provided in the main project directory **Postman collection** and **environment** into Postman.
- **Fraud Pipeline.postman_collection.json** and **Fraud Pipeline Env.postman_environment.json**
- Use the collection to test transaction submission, JWT authentication, and fraud rule scenarios. 
- If you want to start with fresh data from the database initialization scripts, run:
 ```bash
 docker compose down -v
 docker compose up
```
- This will remove the existing PostgreSQL volumes and recreate the database from scratch.

## Core Features
- **Transaction Management & Persistence**: Stores transactions in PostgreSQL and provides fast retrieval for fraud checks.  
- **Hazelcast Caching**: Maintains three main caches with atomic updates and distributed locks to prevent race conditions:  
  - **Recent Locations** – used by the **High Distance Rule** to quickly retrieve a user’s transactions within the last 30 minutes for location-based fraud validation.  
  - **Recent Countries** – used by the **Multi-Country Rule** to track the countries of a user’s recent transactions within the last 10 minutes.  
  - **Blacklisted Countries** – used by the **Blacklisted Country Rule** to check whether a transaction originates from a blacklisted country.  
- **Database Fallback & Indexing**:  
  - **Recent Transactions by User** – for distance checks if Hazelcast cache is empty; uses DB indexes on `userId` and `transactionTimestamp`.  
  - **Blacklisted Countries Lookup** – fallback to DB with an index on `countryCode`.
- **Fraud Rules Engine**: Evaluates transactions using configurable rules:  
  - Blacklisted countries - A transaction originates from a blacklisted country.
  - High geographic distance from recent activity - Two transactions from different locations on Earth occur within the last 30 minutes and the distance between them exceeds 300 km.
  - Excessive transaction rate per minute  - A user has created more than 10 transactions within the last 1 minute.  
  - Multiple countries within a short timeframe - A user has created transactions in 3 or more different countries within the last 10 minutes.
- **JWT-Based Authentication**: Secure endpoints using JWT tokens containing user email claims.  
- **Idempotent Handling**: Ensures repeated transaction submissions produce consistent results without reprocessing.  
## Architecture Highlights
- **Layered Design**:
  - **Api** – Request/Response contracts, Error handling structure - error wrappers, exceptions, enums and message constants, API routes.
  - **Core** – Fraud rules and transaction validation, JWT issue and validation, service logic Unit tests.  
  - **Persistence** – Repository layer, Hazelcast cache management, and database access.  
  - **REST Layer** – Exposes endpoints for transaction submission and authentication, flyway migration scripts.  
- **Performance-Oriented**: Combines Hazelcast caches with DB indexes to handle high-volume transaction streams efficiently.
  - **DB Indexes** – 2 indexes to faster lookups: for transactions by userId and timestamps, and for blacklisted countries as a cache fallback - by country code
  - **Flyway Migrations** - Flyway migration scripts for DB:
    - Idempotent sql scripts for table creation
    - Idempotent script for DB triggers upon record updates. Updates are prohibited.
    - DB script for populating initial data.
- **Extensible Rule System**: New fraud detection rules can be added without modifying the core service logic.
- **Code style and format**: Maven Spotless Plugin is used to enforce a consistent code style across the project. 

