# Productivity Monitoring App

A comprehensive productivity monitoring application that uses camera-based computer vision to detect user distraction and track focus levels. The application provides real-time monitoring, detailed analytics, and productivity reports to help users improve their work habits.

## Technology Stack

- **Backend**: Spring Boot 3.1.x (Java 17+)
- **Frontend**: React.js 18.x with TypeScript
- **Database**: PostgreSQL 15+
- **Real-time Communication**: WebSocket
- **Authentication**: JWT

## Features

- 🎥 Real-time camera-based distraction detection
- 📊 Comprehensive analytics and reporting
- 🔔 Real-time alerts and notifications
- 📈 Productivity trends and insights
- 🔐 Secure authentication and user management
- ⚙️ Customizable settings and preferences
- 📱 Responsive design

## Project Structure

```
productivity-monitoring-app/
├── backend/          # Spring Boot backend
├── frontend/         # React.js frontend
├── database/         # Database scripts
├── docs/             # Documentation
└── docker/           # Docker configuration
```

## Getting Started

### Prerequisites

- Java 17+
- Node.js 18+
- PostgreSQL 15+
- Maven 3.8+

### Backend Setup

1. Navigate to backend directory:
```bash
cd backend
```

2. Configure database in `src/main/resources/application.properties`

3. Run the application:
```bash
mvn spring-boot:run
```

### Frontend Setup

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start development server:
```bash
npm start
```

## API Documentation

See [docs/API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md) for detailed API documentation.

## GitHub Repository

The project is ready to be pushed to GitHub. See [GITHUB_SETUP.md](GITHUB_SETUP.md) for instructions.

Repository URL: https://github.com/mdung/productivity-monitoring-app

## License

MIT License

