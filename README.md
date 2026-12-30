# Leave Request Management System

REST API where employees submit and view leave requests.
**Stack:** Java 21, Spring Boot 4, Spring Data JPA, MySQL 8.4, Docker.

## Data model
`employees (1) ──< (many) leave_requests` via `leave_requests.employee_id`.

## Run
```bash
cp .env.example .env      # then change the password
docker compose up --build
```
Tests (in-memory H2, needs JDK 21 and Maven): `mvn verify`

## API
| Method | Path | Purpose |
|---|---|---|
| POST | `/api/employees` | Register an employee |
| POST | `/api/employees/{id}/leave-requests` | Submit a request |
| GET | `/api/employees/{id}/leave-requests` | View an employee's requests |
| GET | `/api/manager/leave-requests/pending` | View pending requests |
| PATCH | `/api/manager/leave-requests/{id}` | Approve or reject, with a comment |

```bash
curl localhost:8080/api/manager/leave-requests/pending

curl -X PATCH localhost:8080/api/manager/leave-requests/1 -H "Content-Type: application/json" \
  -d '{"decision":"APPROVED","comment":"Enjoy your leave"}'
```

A decision is final: only `PENDING` requests can change. Rejections need a comment.

```bash
curl -X POST localhost:8080/api/employees -H "Content-Type: application/json" \
  -d '{"name":"Asha","email":"asha@example.com","department":"IT"}'

# use today's date or later
curl -X POST localhost:8080/api/employees/1/leave-requests -H "Content-Type: application/json" \
  -d '{"type":"SICK","startDate":"2027-01-11","endDate":"2027-01-12","reason":"Fever"}'

curl localhost:8080/api/employees/1/leave-requests
```

## Validation
- All fields are required; reason is at most 500 characters.
- Dates cannot be in the past, and the end date cannot precede the start date.
- Overlapping pending or approved requests are rejected (409).

## Limitations and next steps
- No authentication yet: anyone who can reach the API can use any employee ID. Add Spring Security before real use.
- Manager endpoints are not restricted to managers, and the deciding manager is not recorded.
- Replace `ddl-auto=update` with Flyway migrations for production.
