# Restful-Booker API Test Automation

![API Tests](https://github.com/TanishkaGh/restful-booker-api-tests/actions/workflows/api-tests.yml/badge.svg)

Automated API test suite for the [Restful-Booker](https://restful-booker.herokuapp.com) hotel booking API, built with **Java, REST Assured, TestNG and Maven**, with a **Postman** collection and **GitHub Actions** CI.

## Tech stack
Java 11 · REST Assured · TestNG · Maven · Postman · GitHub Actions

## What's covered
| Test class | Tests | What it checks |
|---|---|---|
| `BookingTests` | 9 | Full CRUD flow: auth token, create, read, update (PUT), partial update (PATCH), delete, 404 after delete |
| `NegativeTests` | 10 | Missing or wrong token (403), invalid ID (404), wrong password, empty/incomplete request bodies |
| `ValidationTests` | 12 | Response time under 2 s, JSON content type, field presence and data types, query parameter search |
| **Total** | **31** | |

## Project structure
```
src/test/java/tests/
 ├── BookingTests.java
 ├── NegativeTests.java
 └── ValidationTests.java
postman/
 ├── Restful-Booker.postman_collection.json
 └── Restful-Booker.postman_environment.json
testng.xml
.github/workflows/api-tests.yml
```

## How to run
```bash
mvn test
```
Tests also run automatically on every push to `main` via GitHub Actions.

## Postman collection
15 requests with 26 automated checks: status codes, response times, field values and chained variables (`token`, `bookingId`).
Import both files from the `postman/` folder and run with the Collection Runner.

## Bugs found
| Issue | Expected | Actual |
|---|---|---|
| Login with wrong password | 401 Unauthorized | 200 OK with "Bad credentials" |
| Create booking with missing fields | 400 Bad Request | 500 Internal Server Error |
| Successful delete status code | 200 / 204 | 201 Created |
