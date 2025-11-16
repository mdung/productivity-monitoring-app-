# Productivity Monitoring Backend

Spring Boot backend for the productivity monitoring application.

## Setup

1. Install PostgreSQL and create a database:
```sql
CREATE DATABASE productivity_monitoring;
```

2. Update `src/main/resources/application.properties` with your database credentials.

3. Run the application:
```bash
mvn spring-boot:run
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### Sessions
- `POST /api/sessions/start` - Start a new monitoring session
- `POST /api/sessions/{id}/end` - End a session
- `GET /api/sessions` - Get all user sessions
- `GET /api/sessions/active` - Get active session

### Monitoring
- `POST /api/monitoring/data` - Send monitoring data
- `POST /api/monitoring/sessions/{id}/finalize` - Finalize session metrics

### Analytics
- `GET /api/analytics/daily` - Get daily statistics
- `GET /api/analytics/weekly` - Get weekly statistics

## WebSocket Endpoints

- `/ws/monitoring` - Real-time monitoring updates
- `/ws/alerts` - Distraction alerts

