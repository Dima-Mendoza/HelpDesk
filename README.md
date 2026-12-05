# Help Desk — Java Ticket Management System

![Java](https://img.shields.io/badge/Java-17-orange)
![Architecture](https://img.shields.io/badge/Architecture-Modular-blue)
![Tests](https://img.shields.io/badge/Tests-22%20Passed-brightgreen)
![Dependencies](https://img.shields.io/badge/Dependencies-None-lightgrey)

A lightweight console-based help desk application built with Java 17. The system manages support tickets, validates state transitions, and demonstrates object-oriented programming and modular software architecture.

Developed as a university project with a focus on software engineering fundamentals, maintainability, separation of concerns, and automated testing.

## Features

- **Ticket Management** — creation, processing, resolution, cancellation, and closure of support tickets.
- **SLA Management** — automatic deadline calculation based on ticket priority.
- **State Validation** — prevention of invalid status transitions.
- **Status History** — tracking state changes with timestamps.
- **User Roles** — Customer, Support Agent, and Administrator.
- **Search and Filtering** — filtering tickets by status, priority, and category.
- **Notification System** — interchangeable Console, Email, and Telegram implementations.
- **Statistics** — aggregation of tickets by status.

## Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Core programming language |
| OOP | Application design |
| Collections Framework | In-memory data storage |
| Optional | Safe repository lookup |
| LocalDateTime | SLA and timestamp management |
| Custom Test Runner | Automated testing |

## Project Structure

```text
src/
├── main/java/helpdesk/
│   ├── Main.java
│   ├── model/
│   ├── service/
│   ├── repository/
│   └── extension/
└── test/java/helpdesk/
    └── TicketTest.java
```

## Architecture

The application separates domain models, business logic, notifications, and data storage.

```mermaid
flowchart TD
    A[Main] --> B[TicketService]
    B --> C[Ticket]
    B --> D[NotificationService]
    B --> E[TicketRepository]
    D --> F[ConsoleNotificationService]
    D --> G[EmailNotificationService]
    D --> H[TelegramNotificationService]
    E --> I[InMemoryTicketRepository]
```

### Design Principles

- **Encapsulation** — internal ticket state is protected and modified only through controlled methods.
- **Inheritance** — different user roles extend a common abstract User class.
- **Polymorphism** — user roles and notification implementations provide different behavior through common abstractions.
- **Abstraction** — interfaces separate business logic from implementation details.
- **Separation of Concerns** — each component has a clearly defined responsibility.

## Ticket Lifecycle

```mermaid
stateDiagram-v2
    [*] --> NEW
    NEW --> IN_PROGRESS
    IN_PROGRESS --> RESOLVED
    RESOLVED --> CLOSED
    NEW --> CANCELLED
    IN_PROGRESS --> CANCELLED
    RESOLVED --> CANCELLED
    CLOSED --> [*]
    CANCELLED --> [*]
```

Invalid state transitions are rejected. Notifications are generated only after successful operations.

## SLA Management

Each ticket receives a deadline based on its priority.

| Priority | Resolution Deadline |
|----------|---------------------|
| CRITICAL | 30 minutes |
| HIGH | 2 hours |
| MEDIUM | 8 hours |
| LOW | 24 hours |

## Getting Started

### Prerequisites

- JDK 17 or later
- Git

No external libraries or build tools are required.

### Build and Run

Run the following commands from the repository root:

```bash
mkdir -p out

javac --release 17 -encoding UTF-8 -d out \
    $(find src/main/java src/test/java -name '*.java')

java -Dfile.encoding=UTF-8 -cp out helpdesk.Main
```

The application demonstrates ticket creation, status transitions, notifications, filtering, statistics, and SLA management.

Console messages are currently in Russian.

## Testing

Run automated checks:

```bash
java -Dfile.encoding=UTF-8 -cp out helpdesk.TicketTest
```

The project includes **22 automated checks** covering:

- Valid and invalid state transitions
- Ticket cancellation
- Input validation
- SLA calculations
- Status history
- Collection encapsulation
- Repository operations
- Search and filtering
- Notification behavior

All 22 checks passed using Java 17 compilation compatibility.

## Engineering Skills Demonstrated

- Object-Oriented Programming
- Modular Software Architecture
- Interface-Based Design
- Dependency Injection
- State Management
- Business Logic Implementation
- Data Validation
- Automated Testing
- Collection Management
- Maintainable Code Design

## Current Limitations

- Data is stored in memory.
- Email and Telegram notifications are simulated.
- The application runs a predefined console scenario.

## Future Improvements

- PostgreSQL integration
- REST API
- Docker containerization
- CI/CD with GitHub Actions
- Unit testing with JUnit
- NLP-based automatic ticket classification
- ML-based ticket priority prediction
