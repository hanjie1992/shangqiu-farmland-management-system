# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

商丘市农业农村局农田管理系统 — enterprise farmland management system for Shangqiu's Agriculture and Rural Affairs Bureau. Full-stack: Vue 3 frontend, Spring Boot backend, DeepSeek AI integration, fertilizer data analysis.

Full architecture and module specification: see the plan file at `~/.claude/plans/ai-kind-stearns.md`.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | Vue 3 (Composition API) + Vite + Element Plus |
| Backend | Spring Boot 4.1.0, Java 21, Spring AI 2.0.0-RC2 |
| AI | DeepSeek via Spring AI (`spring-ai-starter-model-deepseek`) |
| Database | JPA (intended: PostgreSQL + PostGIS) |
| Security | Spring Security (intended: JWT + RBAC) |
| Auth | Spring Security Starter (dependency present, not yet configured) |

## Project Structure

```
├── client/                  # Vue 3 + Vite frontend (scaffold)
│   └── src/
│       ├── App.vue
│       ├── main.js
│       ├── components/      # Reusable components
│       └── assets/          # Static assets
├── server/                  # Spring Boot backend (scaffold)
│   └── src/main/java/com/sqnu/server/
│       └── ServerApplication.java
├── 肥料结果数据/             # Fertilizer data analysis results (see below)
└── CLAUDE.md
```

## Commands

### Frontend (`client/`)
```bash
cd client
npm install              # Install dependencies
npm run dev              # Start dev server (default: http://localhost:5173)
npm run build            # Production build
npm run preview          # Preview production build
```

### Backend (`server/`)
```bash
cd server
./mvnw spring-boot:run   # Start Spring Boot (requires Java 21)
./mvnw test              # Run tests
./mvnw clean package     # Build JAR
```

## Fertilizer Data (`肥料结果数据/`)

9 Excel result files from a Python analysis pipeline on Anhui Province fertilizer registration data (2,926+ products). The Python script is `完整代码规范版本.py` (677 lines).

| File | Content |
|------|---------|
| `result1_1.xlsx` | Standardized product names (2,926 rows) |
| `result1_2.xlsx` | Products with total inorganic nutrient (N+P2O5+K2O) |
| `result2_1.xlsx` | Compound fertilizers binned into 10 groups by nutrient % |
| `result2_2.xlsx` | Organic fertilizers cross-binned (nutrient × organic matter) |
| `result2_3.xlsx` | K-Means clustering results (4 clusters, 7,620 rows) |
| `result3_2.xlsx` | Valid organic products (post-2021-10-01), province extracted |
| `result3_3.xlsx` | Jaccard similarity matrix (11×11 companies) |
| `result4_1.xlsx` | Extracted fertilizer attributes (N/P/K/organic/chlorine) |
| `result4_2.xlsx` | Ingredient lists (ingredient name + percentage, 988 rows) |

Column schema for result1_1/result1_2: `序号, 企业名称, 产品通用名称, 产品形态, 总氮百分比, P2O5百分比, K2O百分比, 总无机养分百分比, 有机质百分比, 正式登记证号, 发证日期, 有效期`

The Python script expects source Excel files at `data/附件1.xlsx` through `data/附件4.xlsx` (not present in this directory).

## Current State

Both `client/` and `server/` are fresh scaffolds with zero custom business logic:
- Server: only `spring.application.name=server` in properties, no controllers/services/entities
- Client: default Vite + Vue 3 template (HelloWorld component, counter demo)
- DeepSeek AI dependency is in `pom.xml` but not yet configured (no API key, no chat client bean)

## Architecture Conventions (for implementation)

- Backend packages per module: `com.sqnu.server.module.{module}.{controller,service,repository,entity,dto,vo}`
- Frontend: `src/{api,components,composables,layouts,router,store,utils,views}`
- REST API prefix: `/api/v1/`
- Unified response: `{code, message, data, timestamp}`
- RBAC with data scope by administrative district (市→县→乡镇→村)
