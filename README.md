# Automated tests for a booking API: 9 checks passed, 3 bugs found

**Built with the [ReleaseOak Java API Automation Starter](https://guptaverse306.gumroad.com/l/java-api-automation-starter)**

This project shows what automated API testing looks like on a real system. We pointed the
ReleaseOak Java API Automation Starter at [Restful Booker](https://restful-booker.herokuapp.com),
a public hotel-booking API made for testers, and wrote 9 checks covering bookings and login.

**Run on 30 Nov 2026: all 9 checks passed in about 15 seconds, and the run found 3 bugs in the API.**

**[See the full test report in your browser](https://hgupta792.github.io/java-api-starter-template-tests-showcase/report/)**: no download, no setup.

| If you are... | Start here |
|---|---|
| **A QA engineer or developer** who wants the same setup for your own API | [Get the starter on Gumroad](https://guptaverse306.gumroad.com/l/java-api-automation-starter) |
| **A product owner, manager or founder** who wants this done for your product | [ReleaseOak](https://releaseoak.com) can set it up for your team: [contact us](https://releaseoak.com/contact/) |

[![The test report: 9 checks, all passed, each with the request and response it checked](report/report-dashboard.png)](https://hgupta792.github.io/java-api-starter-template-tests-showcase/report/)

*The test report (click the picture to open it). Each check lists the calls it made and what came back. Passwords are hidden as `***`.*

---

## The 3 bugs the tests found

Tests don't only confirm what works. They also show where an API behaves in ways that cause
trouble for the apps and people using it.

| What the API does | What it should do | Why it matters |
|---|---|---|
| A **failed login** answers "200 OK" (success) with the text "Bad credentials" | Answer "401 Unauthorized" | Apps and monitoring tools that read the status code can treat a failed login as a success |
| A **successful delete** answers "201 Created" | Answer "200 OK" or "204 No Content" | Misleading for anyone building on the API; tools may log a delete as something new being created |
| A booking with **missing required fields** crashes with "500 Internal Server Error" | Answer "400 Bad Request" and say which field is missing | Users get a server error instead of a helpful message, and the team's monitoring sees what looks like an outage |

## What was tested

| # | Check | In plain words | Result |
|---|---|---|---|
| 1 | Health check | The API is up and answering | Passed |
| 2 | Create and read back | A new booking is saved exactly as sent (name, price, dates) | Passed |
| 3 | Search by guest name | A new booking can be found by the guest's name | Passed |
| 4 | Full update with login | A logged-in user can change a booking | Passed |
| 5 | Partial update | Changing one detail leaves the rest of the booking untouched | Passed |
| 6 | Update without login | Someone who is not logged in cannot change a booking | Passed |
| 7 | Delete | A deleted booking is really gone | Passed |
| 8 | Wrong password | A wrong password does not get access | Passed |
| 9 | Incomplete booking | A booking with missing details is not accepted | Passed |

**[Open the full report](https://hgupta792.github.io/java-api-starter-template-tests-showcase/report/)**: click any check
on the left to see the calls it made and the answers it got. (The report file itself is
[`report/index.html`](report/index.html) in this repository.)

## What is in this repository

- **The tests written for the booking API:** 8 small Java files and 2 settings files, in `demo-layer/`.
- **The report** from the run, in `report/`.

The test framework underneath (making the calls, handling login, writing the report, hiding
passwords) is the paid starter, and it is **not** included here. So this repository is for reading,
not for running: the tests only run once they are added to the starter.

---

## For engineers: how it is built

### What the starter provides and what was added

| Part | Where it comes from | Files | Lines |
|---|---|---|---|
| Base API client, base test, config loader (`-D` flags, env vars, `test.properties`), auth token handling, JSON test-data loader | Starter (not in this repo) | 5 | part of 455 |
| HTML report (Extent), JUnit 5 listener, optional HTTP logging with masking, response assertions | Starter (not in this repo) | 4 | part of 455 |
| Maven build (`pom.xml`: JUnit 5, REST Assured, Jackson, ExtentReports, Lombok) | Starter (not in this repo) | 1 | 71 |
| **Booking API layer** | **Added for this showcase (this repo)** | **8 Java + 2 settings/data** | **379 Java + 39 settings/data** |

No starter file was changed. The starter is pointed at the new API through settings in
`test.properties`, not code changes.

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
| `tests/BookingAPITests.java` | 157 | The 9 checks |
| `../resources/testSpecificData.json` | 16 | Test data: Restful Booker's published demo login and one sample booking |
| `../resources/test.properties` | 23 | Settings that point the starter at Restful Booker |

### The checks in technical terms

1. `GET /ping` answers.
2. `POST /booking`, then `GET /booking/{id}` returns the same last name, price and check-in date.
3. `GET /booking?firstname=&lastname=` returns the new id.
4. `PUT /booking/{id}` with the token changes price and additional needs.
5. `PATCH /booking/{id}` changes one field; last name is unchanged.
6. `PUT` without the token returns `403`.
7. `DELETE /booking/{id}`, then `GET` returns `404`.
8. `POST /auth` with a wrong password returns `"reason": "Bad credentials"` and no token.
9. `POST /booking` with only a first name returns `400` or higher (today: `500`).

The tests pass against the API as it behaves today; the three bugs above are written into
the report as findings.

### How to run it (if you own the starter)

1. Unzip the starter (v1.1 or later).
2. Copy the `src` folder from `demo-layer/` over the starter's `src` folder. When asked, replace
   `test.properties` and `testSpecificData.json`.
3. Delete the starter's own example test, `src/test/java/api/tests/UsersAPITests.java`
   (it tests a different demo API, so it would fail against Restful Booker).
4. From the starter folder, run:

```
mvn test
```

   Or open the folder in VS Code or IntelliJ and press Run on `BookingAPITests`.
5. Open `target/extent-reports/index.html`.

Tested with Java 21 and Maven 3.9.

### Settings (`src/test/resources/test.properties`)

| Setting | Why |
|---|---|
| `base.url` | Point the starter at Restful Booker |
| `auth.default.login=false` | Skip the starter's example login; this API logs in through `/auth` |
| `auth.header.name=Cookie`, `auth.header.prefix=token=` | Restful Booker expects the token as `Cookie: token=<value>` |
| `accept.header=application/json` | Restful Booker needs it; the starter does not send it unless asked |
| `report.http.log=full` | Put request and response bodies in the report, with `password` and `token` values masked as `***` |
| `environment` | Label shown in the report |

Any setting can be overridden for one run with `-Dkey=value` (for example `mvn test -Dreport.http.log=none`).
The login uses Restful Booker's public demo account. For other credentials, set the environment
variables `AUTH_USERNAME` and `AUTH_PASSWORD` instead of editing files.

### About the report

- Request and response bodies are logged; passwords and tokens are shown as `***`.
- Headers (where the token travels) are never written to the report.
- Booking ids belong to Restful Booker's shared practice database, which is reset regularly.

---

**Want this for your own API?**
Do it yourself with the [Java API Automation Starter](https://guptaverse306.gumroad.com/l/java-api-automation-starter),
or have [ReleaseOak](https://releaseoak.com/contact/) set it up for your team.
