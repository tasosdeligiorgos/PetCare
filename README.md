# PetCare

## Overview

PetCare is a veterinary management web application developed
as a university group project for the Distributed Systems
course at Harokopio University of Athens.

The application provides a platform for pet owners and
veterinarians to manage pets, veterinary appointments
and medical notes.

## Features

### Pet Owners

- User registration and authentication
- Personal dashboard
- Pet registration and management
- Veterinary appointment booking
- Viewing medical notes

### Veterinarians

- User authentication
- Appointment management
- Viewing scheduled appointments
- Adding medical notes for pets
- Access to an external API service

## Technologies

| Technology | Purpose |
| --- | --- |
| Java 21 | Programming language |
| Spring Boot 4 | Application framework |
| Spring MVC | Web application architecture |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| H2 Database | Local database |
| Thymeleaf | Server-side templates |
| HTML and CSS | User interface |
| Swagger / OpenAPI | REST API documentation |
| Maven | Build and dependency management |
| Git and GitHub | Version control |

## Architecture

The application follows a layered architecture based
on the Model-View-Controller (MVC) pattern.

- Model: Application entities and domain objects
- Repository: Database access
- Service: Business logic
- Controller: HTTP request handling
- View: Thymeleaf templates and HTML/CSS
- Security: Authentication and role-based access

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 21
- Git

The Maven Wrapper is included in the repository.
A separate Maven installation is not required.

### Clone the repository

```bash
git clone https://github.com/tasosdeligiorgos/PetCare.git
cd PetCare
```

### Build and test

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux / macOS:

```bash
./mvnw clean verify
```

### Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```

Open the application in your browser:

http://localhost:8080

## API Documentation

Swagger UI:

http://localhost:8080/swagger-ui/index.html

## Demo Accounts

The application automatically initializes demonstration
accounts and sample data when the database is empty.

| Role | Username | Password |
| --- | --- | --- |
| Pet Owner | owner1 | 1234 |
| Veterinarian | vet1 | 1234 |

These accounts are intended exclusively for local
development and demonstration purposes.

## Database

The application uses a local file-based H2 database.

Database files are generated automatically and are
excluded from version control.

The current Hibernate configuration recreates the
database schema during application startup.

## Academic Context

- University: Harokopio University of Athens
- Department: Informatics and Telematics
- Course: Distributed Systems
- Project type: Academic group project

## Limitations

This application was developed for educational purposes.

It is not intended for production use.
The current security configuration, database settings
and demonstration credentials are designed for local
development and testing.
