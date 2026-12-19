# OrangeHRM UI Test Automation

Automated UI tests for the [OrangeHRM demo site](https://opensource-demo.orangehrmlive.com/), covering
login, employee search, employee creation, employee editing and leave requests.

## Prerequisites

| Tool | Version used | Notes |
|---|---|---|
| Java (JDK) | 11.0.17 | The project compiles for Java 11 |
| Maven | 3.8.7 | 3.6.3 or newer should work |
| Browser | Chrome, Edge or Firefox | Drivers are downloaded automatically by Selenium Manager |
| Allure CLI | 2.46.2 | Only for viewing reports: `npm install -g allure-commandline` (needs Node.js) |

An internet connection is required, because the tests run against the public demo site.

## Technologies

| Technology | Version | Purpose |
|---|---|---|
| Selenium | 4.55.0 | Browser automation |
| TestNG | 7.12.0 | Test runner, groups and suites |
| Allure | 2.35.6 | Reporting (3.x requires Java 17) |
| AspectJ weaver | 1.9.27 | Makes Allure `@Step` annotations work |
| Maven Surefire | 3.5.6 | Runs the tests (3.7.0+ requires Maven 3.9) |

## Quick start

```bash
git clone https://github.com/aymansamir1312/orangehrm-automation.git
cd orangehrm-automation
mvn clean test
allure serve target/allure-results
```

## Running tests

| Goal | Command |
|---|---|
| All tests | `mvn test` |
| One test class | `mvn test -Dtest=EmployeeTest` |
| One test method | `mvn test -Dtest=EmployeeTest#editedEmployeeShouldBePersisted` |
| TestNG suite | `mvn test -DsuiteXmlFile=testng.xml` |
| Smoke group | `mvn test -Dgroups=smoke` |
| Regression group | `mvn test -Dgroups=regression` |
| Headless | `mvn test -Dheadless=true` |
| Another browser | `mvn test -Dbrowser=firefox` |

In PowerShell, quote properties whose name contains a dot: `mvn test "-Dtimeout.explicit=60"`.

`mvn test` runs `testng.xml` by default.

## Test scenarios

| Class | Test | Groups |
|---|---|---|
| `LoginTest` | `loginPageShouldDisplayAllElements` | smoke, regression |
| `LoginTest` | `validLoginShouldOpenDashboard` | smoke, regression |
| `LoginTest` | `invalidLoginShouldShowError` (additional scenario) | regression |
| `EmployeeTest` | `searchShouldReturnMatchingEmployee` | smoke, regression |
| `EmployeeTest` | `createdEmployeeShouldBePersisted` | regression |
| `EmployeeTest` | `editedEmployeeShouldBePersisted` | regression |
| `LeaveTest` | `submittedLeaveShouldBeListed` | regression |

## Reports

Each run writes its results to `target/allure-results`.

```bash
# Build a temporary report and open it
allure serve target/allure-results

# Build a single HTML file that can be shared
allure generate --single-file target/allure-results -o target/allure-report
```

The report shows test names, status, duration, steps, failure messages with stack traces, and screenshots.
Use `mvn clean test` before making a report; otherwise results from earlier runs are mixed in.

**Examples online** (open directly in the browser):

- [Full run](https://aymansamir1312.github.io/orangehrm-automation/sample-report/)
- [Failure example](https://aymansamir1312.github.io/orangehrm-automation/sample-report/failure-example.html)

**Examples in this repository** (download and open in a browser):

- [`docs/sample-report/index.html`](docs/sample-report/index.html): a full run of all tests.
- [`docs/sample-report/failure-example.html`](docs/sample-report/failure-example.html): one assertion was broken
  **on purpose** to show how a failure and its automatic screenshot are reported.

The computer name was replaced with `local` in both files.

## Screenshots

Tests attach screenshots to the report at important checkpoints. `TestListener` also takes one automatically
whenever a test or its setup fails.

| File in `docs/screenshots` | Shows |
|---|---|
| [`01-login-dashboard.png`](docs/screenshots/01-login-dashboard.png) | Dashboard after login |
| [`02-employee-search.png`](docs/screenshots/02-employee-search.png) | Search result for an existing employee |
| [`03-employee-created.png`](docs/screenshots/03-employee-created.png) | Newly created employee |
| [`04-created-employee-in-list.png`](docs/screenshots/04-created-employee-in-list.png) | The new employee found in the list |
| [`05-employee-updated.png`](docs/screenshots/05-employee-updated.png) | Edited employee after a page refresh |
| [`06-leave-request.png`](docs/screenshots/06-leave-request.png) | Submitted leave request |

## Configuration

Settings are in `src/test/resources/config.properties`. Any of them can be overridden with `-Dkey=value`.

| Key | Default | Meaning |
|---|---|---|
| `base.url` | demo site | Application address |
| `username`, `password` | demo account | The public credentials shown on the demo login page |
| `browser` | `chrome` | `chrome`, `edge` or `firefox` |
| `headless` | `false` | Run without a visible browser |
| `timeout.explicit` | `30` | Maximum seconds to wait for an element or condition |
| `timeout.pageLoad` | `120` | Maximum seconds to wait for a page to load |

For a private environment, pass the password with `-Dpassword=...` instead of saving it in the file.
Passwords are not written to the Allure step data.

**Why the timeouts are high:** every test starts a new browser, which downloads the application's JavaScript
again. On the demo site this took between 3 and 50 seconds. The values are maximums, so they do not slow down
normal runs. If the site is slower still or offline, tests fail during setup with a timeout.

## Architecture

```
Tests        scenarios and assertions only
  |
Pages        locators and user actions, no assertions  --  Components: parts shared by several pages
  |
WaitUtils    all explicit waits
  |
DriverManager (ThreadLocal)  <-  DriverFactory  <-  ConfigReader
```

- **Page Object Model:** locators are only in page and component classes, never in tests.
- **Independent tests:** each test has its own browser and creates the data it needs, so tests can run alone and in any order.
- **No `Thread.sleep`:** all waiting is done with explicit waits in `WaitUtils`.
- **No row numbers:** `DataTable` finds rows by a cell value and columns by their header text.
- **Sequential runs:** the driver is stored per thread, so test classes could run in parallel, but the suite
  runs one test at a time because the demo site is shared and slow.

## Project structure

```
├── pom.xml
├── testng.xml                     default suite
├── docs/
│   ├── sample-report/             example Allure reports
│   └── screenshots/               evidence of the main scenarios
└── src/test/
    ├── java/com/orangehrm/
    │   ├── base/                  BaseTest: opens the browser; afterwards deletes created employees and closes it
    │   ├── components/            SideMenu, TopBar, LeaveMenu, DataTable, Toast
    │   ├── config/                ConfigReader
    │   ├── data/                  TestDataFactory and data classes
    │   ├── driver/                DriverFactory, DriverManager
    │   ├── listeners/             TestListener: screenshot on failure
    │   ├── pages/                 one class per page
    │   ├── tests/                 LoginTest, EmployeeTest, LeaveTest
    │   └── utils/                 WaitUtils, ScreenshotUtils, EmployeeCleaner
    └── resources/                 config.properties, logging settings
```

## Test data strategy

| Data | How it is handled |
|---|---|
| New employees | Names, IDs and logins get a unique suffix (timestamp plus random characters) |
| Employee ID | The test checks that OrangeHRM generates an ID, then saves a unique one, because another demo user could be given the same generated ID |
| Existing employee for search | Picked from the list at runtime. Only a name with exactly one autocomplete suggestion is used, because the demo contains duplicate names; otherwise the next candidate is tried |
| Leave dates | Two consecutive working days, at least a week from today. Two days, because a single day could be a public holiday, which OrangeHRM rejects |
| Leave type | The first one available on the site |
| Date format | Read from the page, because any demo user can change it |

The leave test creates its own employee with a login and leave balance, then applies as that employee.
It therefore does not depend on the shared Admin account's leave balance.

### Cleanup

The demo site is shared, so tests remove what they create:

1. The employee ID is registered for cleanup **before** the employee is saved, so a test that fails halfway is still cleaned up.
2. After each test, `EmployeeCleaner` logs in as Admin, deletes the employee, and searches again to confirm it is gone.
   In the report this appears in the test's tear down as the step "Clean up created employees".
3. Deleting an employee also removes their login and leave requests, so these need no separate cleanup.
4. A cleanup problem is logged as a warning with the employee ID. It does not change the test result.

**Limitation:** if the browser crashes or the site goes offline during a test, its employee can remain.
Such records have the first name `Automation` or `Edited` and the middle name `Test`, and their unique values
never conflict with later runs.

## Known limitations

- Other people use and change the demo site at the same time. This can occasionally affect a run.
- The full suite was run in Chrome. Edge and Firefox were checked with the smoke group only.

## Development approach

I defined the architecture and coding rules (in `CLAUDE.md`) and used Claude Code as an AI pair programmer to implement them.
I reviewed each step and directed fixes for flakiness and design issues, such as the unique-name search and making cleanup
visible in the report, and required that passwords stay out of the report.
I verified the suite with repeated runs, including headless runs.
