# Restful-Booker API Test Automation

API test suite for the [Restful-Booker](https://restful-booker.herokuapp.com) hotel booking API.

## What's tested
- **Full CRUD flow:** create, read, update (PUT), partial update (PATCH), delete
- **Authentication:** token generation and token-protected endpoints
- **Search:** filtering bookings with query parameters
- **Negative tests:** missing token, wrong token, invalid ID, wrong password, incomplete data

## Postman collection
- 15 requests, 26 automated tests
- Checks status codes, response time (under 2 seconds), response fields and values
- Uses environment variables (`baseUrl`, `token`, `bookingId`) and chains requests with scripts

### How to run
1. Import `Postman.json` and `Restful-Booker.postman_environment.json` into Postman
2. Select the **Restful-Booker** environment
3. Run the collection with the Collection Runner

## Bugs found
| Issue | Expected | Actual |
|---|---|---|
| Login with wrong password | 401 Unauthorized | 200 OK with "Bad credentials" |
| Create booking with missing fields | 400 Bad Request | 500 Internal Server Error |
| Delete booking success code | 200 / 204 | 201 Created |

## Coming next
- REST Assured + TestNG automation in Java (Maven)
- GitHub Actions CI pipeline
