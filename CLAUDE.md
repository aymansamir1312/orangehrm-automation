# Project: OrangeHRM Senior QA Automation Assessment

The assessment requirements were provided separately and are not included in this repository.

## Stack (do not change)
- Java 11 (installed locally: JDK 11.0.17, Maven 3.8.7). Do NOT use Java 17+ features or set release > 11
- Selenium 4 (Selenium Manager handles drivers, no WebDriverManager needed)
- TestNG (groups: smoke, regression)
- Allure for reporting
- AUT: https://opensource-demo.orangehrmlive.com/

## Architecture rules
- Page Object Model: one class per page under `src/test/java/.../pages`
- Locators live inside page classes only, never in tests
- `BaseTest` handles driver setup/teardown; driver stored in `ThreadLocal`
- Config (URL, username, password, timeouts, browser, headless) in `src/test/resources/config.properties`, read via a `ConfigReader` class; allow override with `-Dkey=value`
- Test data generated at runtime (`TestDataFactory`): unique names with timestamp/random suffix, leave dates calculated from today (skip weekends)

## Coding rules
- NO `Thread.sleep`. Use explicit waits (`WebDriverWait` + `ExpectedConditions`) through a shared `WaitUtils`
- NO hard-coded row indexes. Find table rows by employee name or ID
- NO hard-coded credentials or dates in test classes
- Every test has clear assertions with meaningful messages
- Prove persistence: after create/edit, search again / refresh / navigate away and re-open the record
- Screenshots at key checkpoints (attached to Allure) and automatically on failure (TestNG listener)
- Clean up created employees in `@AfterClass`/`@AfterMethod` where possible; document strategy in README

## Working style
- Build one step at a time. After each step, run it (`mvn test -Dtest=...`) and confirm it passes before moving on
- Before writing a file, explain in 2-3 lines what it does and why
- After writing, explain any non-obvious design decision
- Keep code simple and readable; a reviewer must understand it quickly

## Commands that must work
- `mvn test`
- `mvn test -Dtest=EmployeeTest`
- `mvn test -DsuiteXmlFile=testng.xml`
- `mvn test -Dgroups=smoke`
- `allure serve target/allure-results`
