# Smart Municipality System (SMS)

An **AI-powered smart governance platform** designed to help municipalities manage citizen complaints **faster, more transparently, and more accountably** using data, maps, and artificial intelligence.

> **Core question:**  
> _How can municipalities react faster, allocate resources better, and increase citizen trust using data and AI?_

---

## 🚀 Project Overview

Smart Municipality System (SMS) is a full-stack municipal complaint management platform built within the scope of **smart governance**.

The system is designed not only to serve citizens, but also to **introduce transparency, accountability, and performance monitoring** into municipal workflows — preventing complaints from being delayed, ignored, or lost.

SMS enables municipalities to:

- React faster to urgent issues
- Allocate resources more efficiently
- Monitor employee workload and performance
- Prevent citizen harm caused by delayed services
- Increase public trust through transparent processes

---

## 🧠 Key Features

- **AI-powered complaint analysis**  
  Automatic category and priority suggestions based on complaint content

- **Map-based hotspot analysis**  
  Visual detection of high-density problem areas using interactive maps

- **Real-time dashboards**  
  Operational and performance insights for administrators and municipal employees

- **Role-based access & workflows**  
  Citizen, employee, and admin panels with controlled permissions

- **End-to-end complaint lifecycle management**  
  Submission → analysis → assignment → resolution → reporting

- **Accountability & auditability**  
  Every complaint is traceable (status, responsible unit, resolution time)

---

## 🛠️ Tech Stack

### Backend

- Spring Boot
- Spring Data JPA
- Liquibase

### Frontend

- React
- TypeScript

### Database

- PostgreSQL

### Maps & Visualization

- Leaflet
- OpenStreetMap

### AI & Decision Support

- OpenAI API

### DevOps & Infrastructure

- Docker
- Docker Compose

---

## 🏗️ Architecture

The project follows a **clean, layered architecture**:

- REST controllers
- Service & DTO layers
- Repository layer
- Database migrations with Liquibase
- Modular React frontend

Sensitive data such as API keys, database credentials, and secrets are **never committed** and are managed via **environment variables**.

---

## 🔐 Configuration & Security

- OpenAI API key is read from the `OPENAI_API_KEY` environment variable
- Database credentials and other secrets are also injected via environment variables
- No production secrets exist in the repository
- Example configuration files are provided for reference only

---

## 🐳 Running the Project (Docker)

### Prerequisites

- Docker
- Docker Compose

### Start the application

```bash
docker compose -f src/main/docker/app.yml up -d

Use Case Focus
SMS is designed as a GovTech and Smart City showcase project, demonstrating how:
Data-driven decision making
AI-assisted prioritization
Geospatial analysis
Transparent workflows
can significantly improve municipal service quality and citizen trust.
📌 Disclaimer
This project is developed for educational, research, and showcase purposes.
It is not an official municipal system.
👤 Author
Omer Faruk Coskun
Computer Engineer | Backend & Full-Stack Developer
Focus areas: Smart Cities, GovTech, AI-powered platforms
```
