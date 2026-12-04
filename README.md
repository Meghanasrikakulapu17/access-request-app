# Access Request App

A small app where an employee asks for access to a tool (GitHub, AWS, Slack or Google Workspace), a manager approves or rejects it, and every step is saved with who did it and when, so it can be shown to an auditor later.

Built for the VigilStack Associate Engineer take-home assignment (Task B).

## What it does
1. **Create a request**: an employee enters their name, picks a system and writes a reason.
2. **See requests**: a list of all requests with status Pending, Approved or Rejected.
3. **Approve or reject**: a manager decides on a pending request. A reason is required when rejecting.
4. **History**: for each request, shows who created, approved or rejected it and when.

There is no login. A dropdown switches between Employee and Manager. The role is sent to the backend in an `X-Role` header, and the backend only lets `MANAGER` approve or reject. (This is a simple stand-in for real login, not real security.)

## Tech
- Backend: Java 25, Spring Boot 4.0, Spring Data JPA, H2 in-memory database (project created with start.spring.io)
- Frontend: React 18 with Vite, plain CSS
- Tests: JUnit 5 and MockMvc (7 API tests plus the default context test)

## How to run

You need Java 25 (the version in `backend/pom.xml`), and Node.js 18+. Maven is not needed separately, because the project includes the Maven wrapper (`mvnw`).

**1. Backend** (runs on http://localhost:8080)
```
cd backend
./mvnw spring-boot:run          # on Windows: mvnw.cmd spring-boot:run
```
Run the tests with `./mvnw test` (Windows: `mvnw.cmd test`). The H2 data is in memory, so it resets every time the backend restarts. You can look at the database at http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:accessdb`, user `sa`, empty password).

**2. Frontend** (runs on http://localhost:5173)
```
cd frontend
npm install
npm run dev
```
Open http://localhost:5173. Type your name at the top (it is used as the requester or manager name), then choose a role.

## API

| Method | URL | What it does |
|---|---|---|
| POST | `/api/requests` | Create a request. Body: `{"requesterName","system","reason"}` |
| GET | `/api/requests` | List all requests, newest first |
| POST | `/api/requests/{id}/approve` | Approve (manager only). Body: `{"managerName"}` |
| POST | `/api/requests/{id}/reject` | Reject (manager only). Body: `{"managerName","reason"}` |
| GET | `/api/requests/{id}/history` | The audit trail for one request |

Status codes: 201 created, 400 bad input (blank field, missing reject reason), 403 not a manager, 404 not found, 409 request already decided.

## How the code is organised (backend)
- `AccessRequest`: the request and its current status.
- `RequestEvent`: one audit line (action, actor, time, note). A new line is added on every create, approve and reject. Lines are never edited, so the history stays trustworthy.
- `AccessRequestService`: all the rules (only PENDING can be decided, rejection needs a reason).
- `AccessRequestController`: the URLs. It also checks the `X-Role` header.
- `ApiExceptionHandler`: turns errors into clean JSON with the right status code.
- `AccessRequestApiTest`: the automated tests.

## AI tools I used
> EDIT THIS SECTION so it is true for you. Write what you actually did.

- Claude: used to help generate the first version of the project structure, and to explain how Spring Boot, JPA and React fit together. I read through each file and ran the app and the tests myself.
- (Add any other tool, for example ChatGPT or Copilot, and what you used it for.)

## What I learned and what I am unsure about
> EDIT THIS SECTION too. Honest gaps are welcome in this assignment.

- Learned: how a REST controller, service and repository work together; why an audit trail should only ever be added to, never edited.
- Unsure about: (write the parts you did not fully understand yet, for example JPA transactions or React hooks).

## What I would do next
- Real login (for example Spring Security) instead of the role dropdown.
- Store the logged-in user's name instead of typing it.
- Move from H2 to Postgres so data survives a restart.
- Optional extra: an AI button that rates the risk of a request.
