# Sample Java BDD Framework

UI test automation framework built with **Java**, **Selenium WebDriver** and **Cucumber (BDD)**, using the Page Object Model.
The current test suite covers the **Google calculator** and doubles as a showcase of Cucumber features
(Scenario Outlines, Rules, data tables, doc strings, custom parameter types, tags, Gherkin in Romanian).

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | 11 or newer | `java -version` |
| Maven | 3.8+ | `mvn -v`, or use the Maven bundled with IntelliJ |
| Browser | Chrome (default), Firefox or Edge | Selenium Manager downloads the matching driver automatically, no manual chromedriver setup |
| IDE (optional) | IntelliJ IDEA | Install the **Cucumber for Java** and **Gherkin** plugins to run scenarios from `.feature` files |

First build (downloads all dependencies):

```bash
mvn clean test-compile
```

## Configuration

`src/test/resources/configuration.properties`

```properties
browser=chrome
googleUrl=https://www.google.com
```

Supported `browser` values: `chrome`, `chrome-headless`, `firefox`, `firefox-headless`, `edge`, `safari` (macOS only), `ie` (Windows only).
Use `chrome-headless` to run without opening a visible browser window (e.g. on CI).

Other settings:

| Key | Default | Meaning |
|---|---|---|
| `browserScope` | `run` | `run` = one browser for the whole run, reused across all features (cookies, including a solved CAPTCHA, carry over); `feature` = a new browser per feature file; `scenario` = a new browser per scenario. A browser that was closed or crashed is replaced automatically. Every scenario starts from google.com. |
| `captchaWaitSeconds` | `120` | How long a test waits for you to solve a Google CAPTCHA by hand. `0` = fail immediately. |

## Running the tests

### A. From IntelliJ

- **One scenario / one feature:** open a `.feature` file under `src/test/resources/projectResources/uiResources/uiFeatures`,
  click the green arrow next to a `Scenario` (or next to `Feature`) and choose **Run**.
- **The whole suite:** open `src/test/java/projectFolders/uiAutomation/runners/CukesRunner.java`,
  right-click it and choose **Run 'CukesRunner'**.
  The runner executes every scenario matching `tags = "@google and not @wip"`.

- **Maven goals from IntelliJ:** open the **Maven** tool window → **Execute Maven Goal** (the `m` icon) and type the goals
  **without** the `mvn` prefix, e.g. `clean test` or `clean test -Dcucumber.filter.tags="@smoke"`.
  IntelliJ adds `mvn` itself; typing `mvn clean test` there fails with `Unknown lifecycle phase "mvn"`.

### B. From the terminal with Maven

```bash
# Run the whole suite (CukesRunner)
mvn clean test

# Run the suite and generate the HTML report (see "Reports" below)
mvn clean verify
```

### C. Run by tag

`-Dcucumber.filter.tags` **replaces** the tags set in the runners (`CukesRunner`, `ApiRunner`),
so add `and not @wip` when you want to keep work-in-progress scenarios out:

```bash
mvn test -Dcucumber.filter.tags="@ui and not @wip"    # only UI (browser) tests
mvn test -Dcucumber.filter.tags="@api"                # only API tests
mvn test                                              # UI + API, runner defaults
```

More examples:

```bash
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@calculator and not @edge-case"
mvn test -Dcucumber.filter.tags="@search or @romana"
```

> In **PowerShell** put the whole argument in quotes:
> `mvn test "-Dcucumber.filter.tags=@smoke"`

Available tags:

| Tag | What it selects |
|---|---|
| `@ui` | Every browser test (default in `CukesRunner`), including the `@hybrid` ones |
| `@api` | Every pure API test, no browser (default in `ApiRunner`) |
| `@google` | Every test that uses google.com |
| `@calculator` | Scenarios that open the calculator and press its keys |
| `@search` | Calculations typed directly in the Google search box |
| `@romana` | The feature written with Romanian Gherkin keywords |
| `@smoke` | A small, fast subset |
| `@regression` | Extra examples (decimal results) |
| `@edge-case` | Edge cases such as division by zero |
| `@mathjs` | The math.js API feature |
| `@negative` | API error cases (invalid expressions) |
| `@hybrid` | UI + API: Google calculator checked against math.js |
| `@wip` | Work in progress, excluded by default (has a pending step) |

### D. Check steps without opening a browser (dry run)

Verifies that every step in the feature files has a matching step definition:

```bash
mvn test -Dcucumber.execution.dry-run=true
```

### E. Re-run only the failed scenarios

Every run of `CukesRunner` writes the failed scenarios to `target/failed.txt`. To run only those again:

```bash
mvn test -Dtest=FailedTestRunner
```

or right-click `FailedTestRunner.java` in IntelliJ and choose **Run**.

### API tests (math.js)

The API tests live in their own folder and have their own runner, `ApiRunner`. They don't open a browser.

```bash
mvn test -Dtest=ApiRunner                                      # API tests only
mvn test -Dtest=ApiRunner -Dcucumber.filter.tags="@negative"   # only the negative API cases
mvn test                                                       # UI + API (both runners)
```

In IntelliJ: right-click `apiAutomation/runners/ApiRunner.java` → **Run**.

They test the public [math.js API](https://api.mathjs.org) (no key needed): GET with plain-text results,
POST with JSON bodies, precision, error responses (400) and JSON schema validation.
`calculatorVsMathJs.feature` (tag `@hybrid`) is a UI + API test: it calculates in the Google calculator
and checks the result against math.js.

### F. Sequential or parallel

Tests run **one at a time by default**. Parallel execution is opt-in with `-Dthreads=<number of browsers>`:

```bash
mvn test                       # sequential (default)
mvn test -Dthreads=4           # parallel, up to 4 browsers at the same time
mvn test -Dthreads=4 -Dcucumber.filter.tags="@smoke"
```

- `-Dthreads` activates the `parallel` Maven profile in `pom.xml`, which turns on Surefire's parallel mode with exactly that many threads.
- With the JUnit 4 Cucumber runner, **feature files** run in parallel: scenarios inside the same feature still run one after another on the same thread.
- Every thread gets its own browser and page objects (`ThreadLocal` in `Driver` and `PageInitializer`), so scenarios don't interfere.
- Running from IntelliJ (feature file or `CukesRunner`) is always sequential.
- Keep the number of threads modest: each thread is a full browser, and many parallel Google searches make a CAPTCHA more likely.
  `browser=chrome-headless` uses less memory for parallel runs.

## Reports, logs and screenshots

| Output | Location |
|---|---|
| Cucumber HTML report | `target/cucumber-default-report` |
| Detailed HTML report (after `mvn verify`) | `target/cucumber-html-reports/overview-features.html` |
| Cucumber JSON | `target/cucumber.json` (UI), `target/cucumber-api.json` (API) |
| API HTML report | `target/cucumber-api-report` |
| Failed scenarios list | `target/failed.txt` |
| Failed re-run report | `target/failed-html-report` |
| Screenshots of failed scenarios | `test-output/Screenshots/run_<yyyy-MM-dd_HH-mm-ss>/` - one folder per run (one `mvn test` or one IntelliJ run), shared by all scenarios and threads; also attached to the reports |
| Log file | `src/test/java/projectFolders/_projectLogs/log.txt` |

> **Important:** `pom.xml` sets `testFailureIgnore=true`, so Maven prints **BUILD SUCCESS even when tests fail**.
> Always check the report or the `Tests run / Failures` line in the console.

## Project structure

```
src/test/java/projectFolders/
├── apiAutomation/
│   ├── clients/                   # MathJsClient (REST Assured requests)
│   ├── runners/                   # ApiRunner
│   └── step_definitions/          # MathJsStepDefs
├── _projectLogs/                  # log.txt
├── _projectUtilities/             # ConfigurationReader, Log
└── uiAutomation/
    ├── models/                    # Operation, Calculation (objects created from feature-file text)
    ├── pages/                     # BasePage, PageInitializer, GoogleHomePage, GoogleCalculatorPage
    ├── runners/                   # CukesRunner, FailedTestRunner
    ├── step_definitions/          # Step classes, Hooks, CalculatorParameterTypes
    └── utilities/                 # Driver (WebDriver setup), Utility (waits, clicks, JS, alerts...)

src/test/resources/
├── configuration.properties       # browser, URLs (Google, math.js)
├── log4j.properties               # logging settings
├── projectResources/uiResources/uiFeatures/
│   ├── googleCalculator.feature            # open the calculator
│   ├── calculatorBasicOperations.feature   # Background, Rule, Scenario Outline, tagged Examples
│   ├── calculatorAdvanced.feature          # data tables, doc strings, regex steps, @wip
│   ├── calculatorSearch.feature            # expressions typed in the search box
│   ├── calculatorRomana.feature            # Gherkin in Romanian (# language: ro)
│   └── calculatorVsMathJs.feature          # UI + API: Google calculator vs math.js
└── projectResources/apiResources/
    ├── apiFeatures/mathjs.feature          # API tests
    └── schemas/mathjsResponse.json         # JSON schema for POST responses
```

## How the framework is organised

- **Feature files** describe behaviour in Gherkin. Every feature should carry `@google` (or the tag set in `CukesRunner`) to be picked up.
- **Page classes** hold the WebElements and actions of one page and extend `BasePage`, which initialises the `@FindBy` fields.
- **PageInitializer** creates one object of every page per thread after the driver starts,
  so step definitions use them through accessors without `new`: `googleHomePage().open()`, `googleCalculatorPage().pressKey("7")`.
- **Driver** keeps one browser per thread; use `getDriver()` (never a stored `driver` field) in pages and utilities.
- **Step definitions** extend `PageInitializer` to access the pages and the static helpers from `Utility`.
- **Hooks** (`Hooks.java`) start the browser according to `browserScope` (by default one for the whole run), open google.com before every scenario,
  take a screenshot when a scenario fails, and close all browsers at the end of the run.
- **Custom types** (`CalculatorParameterTypes.java`) turn text into objects: `{operation}` for `plus | minus | times | divided by`,
  and data-table rows into `Calculation` objects.

### Adding a new test

1. Write the scenario in a `.feature` file under `uiFeatures/` and tag it.
2. Add the elements and actions to an existing page, or create a new page that extends `BasePage` and register it in `PageInitializer`
   (a `ThreadLocal` field, a line in `initialize()` and `removePages()`, and an accessor method).
3. Implement the steps in a class under `step_definitions/` that extends `PageInitializer`.
4. Run the dry run (section D) to make sure every step is matched, then run the scenario.

## Troubleshooting

| Symptom | Cause / fix |
|---|---|
| `WARNING: Unable to find CDP implementation matching ...` | Selenium is older than your Chrome version. Harmless for these tests; update `selenium-java` in `pom.xml` to get rid of it. |
| Browser shows Google's "unusual traffic" / "I'm not a robot" page | Google detected automated searches. With a visible browser the test pauses for `captchaWaitSeconds` (default 120) so you can solve it by hand, then continues; in headless mode it fails immediately with a clear message. To see it less often: run sequentially, run a subset (`@smoke`), and wait a while between runs. |
| Steps show as **undefined** | The step text doesn't match any step definition. Run the dry run (section D); Cucumber prints a code snippet to copy. |
| `NullPointerException` in `Driver.getDriver()` | The `browser` value in `configuration.properties` is misspelled or the file wasn't found (run from the project root). |
| A calculator key can't be found | Google changed the widget. Update the locators in `GoogleCalculatorPage` (`KEYS` map and `CALCULATOR`). |
