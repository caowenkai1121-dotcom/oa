# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Enterprise OA (Office Automation) System - a full-stack application for office workflow management including approval workflows, attendance, scheduling, and document management.

## Tech Stack

**Backend:** Spring Boot 2.7.x + MyBatis-Plus + MySQL 8.0 + Redis + Spring Security + JWT

**Frontend:** Vue 3 + Element Plus + Pinia + Vue Router + Axios + Vite

## Commands

### Backend (oa-backend/)
```bash
mvn spring-boot:run          # Start backend server (port 8080)
mvn compile                  # Compile backend
mvn test                     # Run tests
```

### Frontend (oa-frontend/)
```bash
npm install                  # Install dependencies
npm run dev                  # Start dev server (port 5173)
npm run build                # Production build
```

### Database (Docker)
```bash
# MySQL and Redis are installed via Docker
# Initialize database
docker exec -i mysql mysql -uroot -p123456 < sql/init.sql
```

## Architecture

### Backend Structure
```
oa-backend/src/main/java/com/oa/
├── config/        # Security, Redis, MyBatis config
├── controller/    # REST endpoints
├── service/       # Business logic (interface + impl/)
├── mapper/        # MyBatis-Plus mappers
├── entity/        # Database entities
├── dto/           # Request DTOs
├── vo/            # Response VOs
├── security/      # JWT filter, UserDetails
├── common/        # Result wrapper, constants
└── exception/     # Global exception handler
```

### Frontend Structure
```
oa-frontend/src/
├── api/           # Axios API calls (per domain)
├── views/         # Page components (organized by module)
├── router/        # Vue Router with permission guards
├── stores/        # Pinia stores (user.js for auth)
├── utils/         # Request wrapper, helpers
├── components/    # Shared components
└── layouts/       # MainLayout with sidebar
```

## Key Patterns

### API Response Format
All backend responses use `Result<T>` wrapper:
```java
Result.success(data) / Result.error(message)
```

### Authentication Flow
1. Login → JWT token stored in localStorage
2. Token sent via `Authorization: Bearer <token>` header
3. Router guard checks token, fetches user info
4. Permissions checked via `userStore.hasPermission()`

### Permission Model
- User types: 1=Employee, 2=Dept Manager, 3=Admin
- Permissions stored as string codes (e.g., `system:user`)
- Admin (`userType === 3`) bypasses all permission checks

## Development Notes

### Adding New Approval Types
1. Create entity in `entity/` with `@TableName`
2. Create mapper interface extending `BaseMapper`
3. Create service interface + impl with `@Service`
4. Create controller with `@RestController`
5. Add API functions in `frontend/src/api/approval.js`
6. Add routes in `frontend/src/router/index.js`

### Approval Flow Design
- Uses LogicFlow library for visual workflow design
- Flow nodes: StartNode → ApprovalNode/CcNode → EndNode
- Flow stored as JSON in `flow_config` column

### Database Conventions
- Primary key: `id` (auto-increment)
- Soft delete: `deleted` (0=active, 1=deleted)
- Timestamps: `create_time`, `update_time`
- Created by: `create_by`
