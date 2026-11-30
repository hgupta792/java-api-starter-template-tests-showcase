# Booking API tests: a showcase for the Java API Automation Starter

**Built with the ReleaseOak Java API Automation Starter**
Get the starter on Gumroad: https://guptaverse306.gumroad.com/l/java-api-automation-starter

This repository shows the starter (v1.1) testing a real public API,
[Restful Booker](https://restful-booker.herokuapp.com), a practice API for testers.
It holds the test code written on top of the starter and the HTML report from a real run.

**Result of the run on 2026-11-30: 9 of 9 checks passed** (about 15 seconds, Java 21, Maven 3.9).

![Extent report from the run: 9 checks, all passed](report/report-dashboard.png)

Full report: [`report/index.html`](report/index.html) (download it and open it in a browser;
GitHub shows HTML files as source code).

> **This folder does not compile on its own.** It contains only the code added for the
> Booking API. The framework it runs on (`base/`, `utils/`, `listeners/` and `pom.xml`)
> is the paid starter and is not included here.

---

## What the starter provides vs what was added

| Part | Where it comes from | Files | Lines |
|---|---|---|---|
| Base API client, base test, config loader (`-D` flags, env vars, `test.properties`), auth token handling, JSON test-data loader | Starter (not in this repo) | 5 | part of 455 |
| HTML report (Extent), JUnit 5 listener, optional HTTP logging with masking, response assertions | Starter (not in this repo) | 4 | part of 455 |
| Maven build (`pom.xml`: JUnit 5, REST Assured, Jackson, ExtentReports, Lombok) | Starter (not in this repo) | 1 | 71 |
| **Booking API layer** | **Added for this showcase (this repo)** | **8 Java + 2 settings/data** | **379 Java + 39 settings/data** |

Files added, in `demo-layer/src/test/java/api/`:

| File | Lines | What it does |
|---|---|---|
| `clients/BookingApiClient.java` | 49 | One method per booking endpoint (ping, list, search, read, create, PUT, PATCH, delete) |
| `clients/BookerAuthClient.java` | 20 | Gets a token from `/auth` and stores it, so later calls send it automatically |
| `models/request/BookingRequest.java` | 64 | Booking request body with a small builder |
| `models/request/BookerAuthRequest.java` | 14 | Login request body |
| `models/response/BookingResponse.java` | 26 | Booking response body |
| `models/response/CreateBookingResponse.java` | 14 | Create response: new id plus the booking |
| `data/BookingDataBuilder.java` | 35 | Valid, updated and incomplete bookings from the JSON test data |
| `tests/BookingAPITests.java` | 157 | The 9 checks below |
| `../resources/testSpecificData.json` | 16 | Test data: Restful Booker's published demo login and one sample booking |
| `../resources/test.properties` | 23 | Settings that point the starter at Restful Booker |

No framework file was changed. Pointing the starter at a new API is done with settings
in `test.properties` (base URL, cookie-based token, `Accept` header, report logging), not code changes.

---

## The 9 checks

1. **Health check responds**: `GET /ping` answers.
2. **A created booking can be read back unchanged**: create, then `GET /booking/{id}` returns the same name, price and dates.
3. **A new booking can be found by guest name**: search by first and last name returns the new id.
4. **An update with a valid token changes the booking**: `PUT` with the token changes price and needs.
5. **A partial update changes only the given field**: `PATCH` one field; the rest stays the same.
6. **An update without a token is refused**: `PUT` with no token gets `403`.
7. **A deleted booking is gone**: `DELETE`, then `GET` returns `404`.
8. **A wrong password gets no token**: login with a wrong password returns "Bad credentials" and no token.
9. **A booking missing required fields is rejected**: create with only a first name is not accepted.

## 3 API behaviours worth reporting

The tests pass against the API as it behaves today, and the report flags these as findings
a QA engineer would raise with the API's owners:

| What happens | What you would expect |
|---|---|
| A failed login returns **200 OK** with `{"reason":"Bad credentials"}` | `401 Unauthorized` |
| A successful delete returns **201 Created** | `200 OK` or `204 No Content` |
| A booking with missing required fields returns **500 Internal Server Error** | `400 Bad Request` with a validation message |

---

## How to run it (if you own the starter)

1. Unzip the starter (v1.1 or later).
2. Copy the `src` folder from `demo-layer/` over the starter's `src` folder. When asked, replace
   `test.properties` and `testSpecificData.json` (they point the starter at Restful Booker).
3. Delete the starter's own example test, `src/test/java/api/tests/UsersAPITests.java`
   (it tests a different demo API, so it would fail against Restful Booker).
4. Run from the starter folder:

```
mvn test
```

   or open the folder in VS Code or IntelliJ and press Run on `BookingAPITests`. No extra settings needed.
5. Open `target/extent-reports/index.html`.

All settings live in `src/test/resources/test.properties`:

| Setting | Why |
|---|---|
| `base.url` | Point the starter at Restful Booker |
| `auth.default.login=false` | Skip the starter's example login; this API logs in through `/auth` |
| `auth.header.name=Cookie`, `auth.header.prefix=token=` | Restful Booker expects the token as `Cookie: token=<value>` |
| `accept.header=application/json` | Restful Booker needs it; the starter does not send it unless asked |
| `report.http.log=full` | Put request and response bodies in the report, with `password` and `token` values masked as `***` |
| `environment` | Label shown in the report |

Any setting can be overridden for one run with `-Dkey=value` (for example `mvn test -Dreport.http.log=none`).

The login uses Restful Booker's public demo account by default. To use other credentials,
set `AUTH_USERNAME` and `AUTH_PASSWORD` as environment variables (or `-Dauth.username` /
`-Dauth.password`) instead of editing files.

## About the report

- HTTP request and response bodies are logged; the password is shown as `***`.
- Headers (where the token travels) are never written to the report.
- Booking ids in the report belong to Restful Booker's shared practice database, which is reset regularly.

---

Made by [ReleaseOak](https://releaseoak.com): QA automation for small software teams.
