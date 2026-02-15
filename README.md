# AI-Assisted Insurance Sales Platform

An intelligent insurance sales platform that combines lead management, AI voice conversations, and personalized product recommendations.

## Overview

This platform enables insurance agents to:
- Manage leads and track interactions
- Schedule AI-powered voice calls with prospects
- Leverage RAG-based product recommendations
- Generate and send personalized prospectuses
- Monitor performance through analytics

## Core Features

### Lead Management
- Import and assign leads to agents
- Track lead status and interaction history
- Automated follow-up scheduling

### AI Voice Bot
- Natural voice conversations using OpenAI Realtime API
- Intelligent need discovery
- Real-time product recommendations
- Automated prospectus generation

### Product Management
- Category-based product organization
- Document and brochure management
- Eligibility rules and premium calculations

### Admin Console
- Centralized configuration management
- API key and model settings
- Performance analytics

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.x + Spring AI
- **Language**: Java 17+
- **Architecture**: Modular Monolith (initial), Microservices (scale)

### Database
- **Primary**: PostgreSQL 15+
- **Vector Store**: PGVector extension
- **Cache**: Redis (planned)

### AI Services
- **Voice**: OpenAI Realtime API
- **LLM**: OpenAI GPT-4
- **Embeddings**: OpenAI text-embedding-3
- **Telephony**: Twilio/Exotel

### Frontend
- **Framework**: React/Next.js
- **UI Library**: TailwindCSS + shadcn/ui

### DevOps
- **Containerization**: Docker
- **Orchestration**: Docker Compose (dev), Kubernetes (prod)
- **CI/CD**: GitHub Actions

## Project Structure

```
insurance-sales-platform/
├── backend/                 # Spring Boot application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
├── frontend/               # React/Next.js application
├── database/              # Database schemas and migrations
│   ├── schema.sql
│   └── migrations/
├── docker/                # Docker configurations
├── docs/                  # Additional documentation
├── versions/             # Version changelog files
├── docker-compose.yml
└── README.md
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 18+ and npm
- Docker and Docker Compose
- PostgreSQL 15+ (or use Docker)

### Quick Start

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd insurance-sales-platform
   ```

2. **Start the database**
   ```bash
   docker-compose up -d postgres
   ```

3. **Initialize the database**
   ```bash
   psql -U postgres -h localhost -f database/schema.sql
   ```

4. **Configure environment variables**
   ```bash
   cp .env.example .env
   # Edit .env with your API keys and configuration
   ```

5. **Run the backend**
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

6. **Run the frontend**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Development Workflow

This project follows an iterative development approach:

1. **Version Tracking**: Each chunk of work is documented in `versions/` directory
2. **Status Updates**: `STATUS.md` tracks current progress and next tasks
3. **Git Commits**: Each chunk is committed with descriptive messages

## Roadmap

### Phase 1 - Core Platform (MVP)
- ✅ Database schema design
- ⏳ Lead and product management APIs
- ⏳ Basic RAG recommendation engine
- ⏳ Email prospectus generation

### Phase 2 - AI Calling
- ⏳ OpenAI Realtime API integration
- ⏳ Voice bot conversation flow
- ⏳ Need extraction and analysis
- ⏳ Automated recommendation

### Phase 3 - Scale & Intelligence
- ⏳ Analytics dashboard
- ⏳ Smart follow-up system
- ⏳ CRM integrations
- ⏳ Multi-language support

## Security & Compliance

- Data encryption at rest and in transit
- Role-based access control (RBAC)
- Call recording consent management
- Audit logging
- GDPR/DPDP compliance ready

## Contributing

Please read CONTRIBUTING.md for details on our code of conduct and development process.

## License

[To be determined]

## Support

For issues and questions, please create an issue in the repository.
