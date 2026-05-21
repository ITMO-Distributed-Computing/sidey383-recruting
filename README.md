[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/v9cQFoXZ)

Recruiting platform. Job seekers can upload resumes, receive offers and respond to them. Employers can post vacancies, view applications, and send offers (invite or reject).

## Services

- `eureka-server` — service discovery, port 8761
- `api-gateway` — API Gateway, port 8080
- `user-service` — employers and job seekers, port 8081
- `posting-service` — vacancies and resumes, port 8082
- `application-service` — applications, offers, responses, port 8083

## Swagger UI

- http://localhost:8081/swagger-ui.html — user-service
- http://localhost:8082/swagger-ui.html — posting-service
- http://localhost:8083/swagger-ui.html — application-service

## REST API

### user-service

- `GET /employers` — list employers
- `GET /employers/{id}` — get employer
- `POST /employers` — register employer
- `DELETE /employers/{id}` — delete employer
- `GET /job-seekers` — list job seekers
- `GET /job-seekers/{id}` — get job seeker
- `POST /job-seekers` — register job seeker
- `DELETE /job-seekers/{id}` — delete job seeker

### posting-service

- `GET /vacancies` — list all vacancies
- `GET /vacancies/{id}` — get vacancy
- `POST /vacancies` — create vacancy
- `PATCH /vacancies/{id}` — update vacancy fields (e.g. `{"status":"CLOSED"}`)
- `DELETE /vacancies/{id}` — delete vacancy
- `GET /resumes/{id}` — get resume
- `GET /resumes/by-job-seeker/{jobSeekerId}` — list resumes for job seeker
- `POST /resumes` — upload resume (`multipart/form-data`: `file`, `jobSeekerId`)
- `DELETE /resumes/{id}` — delete resume

### application-service

- `POST /applications` — apply for vacancy
- `GET /applications/{id}` — get application
- `GET /applications/by-vacancy/{vacancyId}` — list applications by vacancy
- `DELETE /applications/{id}` — withdraw application
- `POST /applications/{id}/offers` — send offer for application
- `GET /offers/{id}` — get offer
- `GET /offers/by-job-seeker/{jobSeekerId}` — list invitations for job seeker
- `POST /offers/{id}/respond` — respond to offer

## Running

Start infrastructure:

```bash
docker-compose up -d
```

Run services (each in a separate terminal):

```bash
./gradlew :eureka-server:bootRun
./gradlew :api-gateway:bootRun
./gradlew :user-service:bootRun
./gradlew :posting-service:bootRun
./gradlew :application-service:bootRun
```

For MinIO (resume uploads), set in `posting-service` application.yml:

```yaml
aws:
  s3:
    endpoint-url: http://localhost:9000
    access-key: minioadmin
    secret-key: minioadmin
```

Run tests:

```bash
./gradlew :user-service:test :posting-service:test :application-service:test
```

## Demo (curl)

```bash
# Register
curl -X POST http://localhost:8080/employers \
  -H "Content-Type: application/json" \
  -d '{"email":"employer@test.com","password":"secret","companyName":"TechCorp"}'

curl -X POST http://localhost:8080/job-seekers \
  -H "Content-Type: application/json" \
  -d '{"email":"seeker@test.com","password":"secret","firstName":"Ivan","lastName":"Ivanov"}'

# Login
EMPLOYER_TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"employer@test.com","password":"secret"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

SEEKER_TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"seeker@test.com","password":"secret"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

# Create vacancy
curl -X POST http://localhost:8080/vacancies \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $EMPLOYER_TOKEN" \
  -d '{"title":"Java Developer","salaryFrom":150000,"salaryTo":200000,"employerId":1}'

# Upload resume
curl -X POST http://localhost:8080/resumes \
  -H "Authorization: Bearer $SEEKER_TOKEN" \
  -F "file=@cv.pdf" \
  -F "jobSeekerId=2"

# Apply
curl -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $SEEKER_TOKEN" \
  -d '{"vacancyId":1,"resumeId":1,"jobSeekerId":2}'

# Send offer
curl -X POST http://localhost:8080/applications/1/offers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $EMPLOYER_TOKEN" \
  -d '{"type":"INVITE","message":"We want you on our team!"}'

# Respond to offer
curl -X POST http://localhost:8080/offers/1/respond \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $SEEKER_TOKEN" \
  -d '{"type":"ACCEPT","message":"Looking forward to it!"}'

# Close vacancy → pending applications become CANCELLED (via Kafka)
curl -X PATCH http://localhost:8080/vacancies/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $EMPLOYER_TOKEN" \
  -d '{"status":"CLOSED"}'
```
