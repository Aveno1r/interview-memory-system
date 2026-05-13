# MVP Card And Review Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first runnable MVP for card management and interval review.

**Architecture:** The backend starts as a Spring Boot 2.7 application with in-memory repositories so the API can run before MySQL and Redis are configured. The frontend is a Vue3/Vite app that calls the backend and presents the card list, card creation form, today's review queue, and review feedback actions.

**Tech Stack:** Java 8, Spring Boot 2.7, JUnit 5, Vue3, Vite.

---

### Task 1: Backend Card And Review Core

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/java/com/example/interviewmemory/InterviewMemoryApplication.java`
- Create: `backend/src/main/java/com/example/interviewmemory/card/*`
- Create: `backend/src/main/java/com/example/interviewmemory/review/*`
- Test: `backend/src/test/java/com/example/interviewmemory/card/CardServiceTest.java`
- Test: `backend/src/test/java/com/example/interviewmemory/review/ReviewServiceTest.java`

- [ ] Write failing tests for creating/listing cards and submitting review feedback.
- [ ] Run targeted backend tests and confirm they fail because implementation is missing.
- [ ] Implement in-memory card storage, review scheduling intervals, and REST controllers.
- [ ] Run backend tests and confirm they pass.

### Task 2: Frontend MVP

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/index.html`
- Create: `frontend/src/main.js`
- Create: `frontend/src/App.vue`
- Create: `frontend/src/api.js`
- Create: `frontend/src/style.css`

- [ ] Create the Vue3/Vite project files.
- [ ] Build the main page with card creation, card list, and today's review sections.
- [ ] Wire API calls to `/api/card/create`, `/api/card/list`, `/api/review/today`, and `/api/review/submit`.
- [ ] Run the frontend build.

### Task 3: Project Documentation And Verification

**Files:**
- Modify: `README.md`

- [ ] Document backend and frontend startup commands.
- [ ] Run backend tests.
- [ ] Run frontend build.
- [ ] Capture any environment limitations clearly.
