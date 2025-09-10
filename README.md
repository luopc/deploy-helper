# Deploy Helper System

A Java Spring Boot + React system for managing deployment tasks with sequential execution.

## System Overview

Deploy Helper is a comprehensive task management system designed to handle server deployment tasks in a controlled, sequential manner. The system ensures that only one deployment task runs at a time, preventing conflicts and resource contention.

### Key Features

- **Sequential Task Execution**: Tasks are executed one at a time in FIFO order
- **Task Management**: Submit, monitor, and cancel deployment tasks
- **Configurable Timeout & Retry**: Customizable failure handling strategies
- **Real-time Monitoring**: Live status updates and execution logs
- **RESTful API**: Complete REST API for task management
- **Responsive UI**: Modern React interface with Ant Design components

## Architecture

### Backend (Spring Boot)
- **Technology Stack**: Java 17, Spring Boot 3.2.1, H2 Database, Maven
- **Key Components**:
  - Task Definition management
  - Sequential task execution engine
  - REST API controllers
  - Database persistence layer

### Frontend (React)
- **Technology Stack**: React 18, TypeScript, Vite, Ant Design
- **Key Features**:
  - Task submission form with validation
  - Real-time task monitoring table
  - Execution log viewer
  - Responsive design

## Project Structure

```
deploy-helper/
├── deploy-service/          # Spring Boot Backend
│   ├── src/main/java/com/deployhelper/
│   │   ├── entity/          # JPA Entities
│   │   ├── repository/      # Data Access Layer
│   │   ├── service/         # Business Logic
│   │   ├── controller/      # REST Controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   └── config/         # Configuration Classes
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
├── deploy-ui/              # React Frontend
│   ├── src/
│   │   ├── components/     # React Components
│   │   ├── services/       # API Services
│   │   ├── types/          # TypeScript Types
│   │   └── App.tsx
│   └── package.json
├── start-backend.cmd       # Windows Backend Startup
├── start-backend.sh        # Linux Backend Startup
├── start-frontend.cmd      # Windows Frontend Startup
├── start-frontend.sh       # Linux Frontend Startup
└── README.md
```

## Quick Start

### Prerequisites

- Java 17 or higher
- Node.js 16 or higher
- Maven 3.6 or higher

### Development Mode

1. **Start Backend Development Server**:
   ```bash
   cd deploy-service
   ./mvnw spring-boot:run
   ```
   Backend will be available at: http://localhost:8080

2. **Start Frontend Development Server**:
   ```bash
   cd deploy-ui
   npm install
   npm run dev
   ```
   Frontend will be available at: http://localhost:5175

### Production Deployment

#### Using Startup Scripts

**Windows:**
1. Run `start-backend.cmd` to build and start the backend service
2. Run `start-frontend.cmd` to build the frontend

**Linux:**
1. Run `./start-backend.sh` to build and start the backend service
2. Run `./start-frontend.sh` to build the frontend

#### Manual Deployment

1. **Build Backend**:
   ```bash
   cd deploy-service
   ./mvnw clean package
   ```

2. **Deploy Backend JAR**:
   ```bash
   java -jar target/deploy-service-1.0.0.jar
   ```

3. **Build Frontend**:
   ```bash
   cd deploy-ui
   npm install
   npm run build
   ```

4. **Serve Frontend**: Deploy the `dist` folder to your web server

## API Documentation

### Task Management Endpoints

- `GET /api/tasks/definitions` - Get all task definitions
- `POST /api/tasks/submit` - Submit a new task
- `GET /api/tasks/active` - Get active (pending/running) tasks
- `GET /api/tasks/all` - Get all tasks
- `GET /api/tasks/{id}` - Get task by ID
- `POST /api/tasks/{id}/cancel` - Cancel a pending task

### Task Submission Request

```json
{
  "taskName": "valuation-service-deploy",
  "version": "1.0.0",
  "parameters": "enableValuation=true, enableStressTest=false, valuationServer=192.168.0.134, reqPoolSize=30",
  "timeoutStrategy": "RETRY"
}
```

### Task Response

```json
{
  "id": 1,
  "taskName": "valuation-service-deploy",
  "version": "1.0.0",
  "parameters": "enableValuation=true, enableStressTest=false",
  "status": "RUNNING",
  "timeoutStrategy": "RETRY",
  "createdAt": "2024-01-01T10:00:00",
  "startedAt": "2024-01-01T10:00:05",
  "completedAt": null,
  "executionLog": "Starting deployment...\n",
  "errorMessage": null,
  "retryCount": 0
}
```

## Configuration

### Backend Configuration (application.properties)

```properties
server.port=8080
spring.application.name=deploy-helper

# Database Configuration
spring.datasource.url=jdbc:h2:mem:deployhelper
spring.datasource.username=sa
spring.datasource.password=

# JPA Configuration
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# H2 Console (for development)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Task Definitions

The system comes pre-configured with sample task definitions:

1. **valuation-service-deploy** - Deploy valuation service
2. **risk-service-deploy** - Deploy risk management service  
3. **database-migration** - Run database migration scripts
4. **stress-test** - Execute stress testing suite

## Usage Guide

### Submitting a Task

1. Open the Deploy Helper UI
2. Select a task from the dropdown
3. Enter the version number
4. Add any required parameters
5. Choose failure strategy (Cancel/Retry)
6. Click "Submit Task"

### Monitoring Tasks

- The task list automatically refreshes to show current status
- Click the eye icon to view detailed execution logs
- Click the stop icon to cancel pending tasks
- Use the refresh button to manually update the list

### Task Status Flow

1. **PENDING** - Task is queued for execution
2. **RUNNING** - Task is currently executing
3. **COMPLETED** - Task finished successfully
4. **FAILED** - Task failed (will retry if strategy is RETRY)
5. **CANCELLED** - Task was manually cancelled

## Development

### Adding New Task Definitions

Task definitions are initialized in `DataInitializer.java`. To add new tasks:

```java
TaskDefinition newTask = new TaskDefinition();
newTask.setTaskName("new-task-name");
newTask.setDescription("Task description");
newTask.setCommandTemplate("command template with {version} and {parameters}");
newTask.setTimeoutMinutes(30);
newTask.setFailureStrategy(FailureStrategy.RETRY);
taskDefinitionRepository.save(newTask);
```

### Customizing Command Execution

Task execution is handled in `TaskExecutionService.java`. The system supports:
- Command template variable substitution
- Timeout handling
- Retry logic
- Cross-platform command execution

## Troubleshooting

### Common Issues

1. **Port Conflicts**: Default ports are 8080 (backend) and 5175 (frontend)
2. **Database Issues**: H2 database is in-memory by default
3. **Command Execution**: Ensure proper permissions for deployment commands

### Logs

- Backend logs: Check console output or configure logging in application.properties
- Frontend logs: Use browser developer tools
- Task execution logs: Available in the UI task viewer

## Security Considerations

⚠️ **Important**: This system is designed for internal deployment environments. For production use, consider:

- Authentication and authorization
- Input validation and sanitization
- Secure command execution
- Network security
- Database security

## Support

For issues and questions:
1. Check the logs for error details
2. Verify system requirements
3. Ensure all dependencies are installed
4. Check network connectivity between frontend and backend