# Centralized Configuration Service with Spring Cloud Config

A centralized Git-backed configuration server using Spring Cloud Config and a client microservice (inventory-service) that consumes configuration dynamically across dev and prod environments.

## Project Structure

```
spring-cloud-config-project/
├── config-repo/                   # Local Git repository with config files
│   ├── inventory-service-dev.yml
│   └── inventory-service-prod.yml
├── config-server/                 # Spring Cloud Config Server (port 8888)
├── inventory-service/             # Spring Boot Config Client (port 8081)
├── docker-compose.yml
├── .env.example
└── README.md
```

## Prerequisites

- Docker and Docker Compose installed
- Ports 8888 and 8081 available on your machine

## Running the Application

```bash
docker-compose up --build
```

Both services will start. The `inventory-service` waits for `config-server` to be healthy before starting.

## Verifying the Setup

### 1. Config Server serves dev configuration
```bash
curl http://localhost:8888/inventory-service/dev
```
Expected: JSON with `propertySources` containing `inventory.maxStock: 100`

### 2. Inventory Service returns active config
```bash
curl http://localhost:8081/api/inventory/config
```
Expected:
```json
{
  "profile": "dev",
  "maxStock": 100,
  "replenishThreshold": 10
}
```

### 3. Health endpoint
```bash
curl http://localhost:8081/api/inventory/health
```
Expected:
```json
{
  "status": "UP",
  "configServer": "connected"
}
```

## Testing the Refresh Mechanism

1. Edit `config-repo/inventory-service-dev.yml`, change `maxStock` to `250`
2. Commit the change:
   ```bash
   cd config-repo
   git add .
   git commit -m "Testing refresh"
   ```
3. Trigger refresh:
   ```bash
   curl -X POST http://localhost:8081/actuator/refresh
   ```
4. Verify the update:
   ```bash
   curl http://localhost:8081/api/inventory/config
   ```
   `maxStock` should now be `250`.

## Testing the Prod Profile

1. Stop services: `docker-compose down`
2. Edit `docker-compose.yml`: change `SPRING_PROFILES_ACTIVE=dev` to `prod` and port `8081:8081` to `8082:8082`
3. Restart: `docker-compose up --build`
4. Test: `curl http://localhost:8082/api/inventory/config`
   Expected: `maxStock: 10000`, `replenishThreshold: 100`

## Environment Variables

See `.env.example` for all variables used in docker-compose.yml.

| Variable | Description | Default |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile (`dev` or `prod`) | `dev` |
| `SPRING_CLOUD_CONFIG_URI` | URL of the Config Server | `http://config-server:8888` |
| `SPRING_CLOUD_CONFIG_SERVER_GIT_URI` | Git URI for config repo (config-server only) | `file:///etc/config-repo` |
