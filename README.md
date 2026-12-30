# Bosea App — Peer-to-Peer Loan Management

Michael Ansah | Portfolio Project 03 | Software Development

Bosea App is an original educational loan management simulation. It records fictional loan agreements and repayments, tracks balances, and shows active, overdue and paid loans. It is not a financial service. No real money, banking information, credit decisions, or user accounts are involved.

## Try the browser demo

Open `docs/index.html` in a modern browser. On macOS:

```bash
open docs/index.html
```

Explore six fictional loans, search and filter by status, create a fictional loan, record payments, export a CSV of the loan register and reset sample data. Changes are stored in the browser when local storage is available. The browser implementation is JavaScript, independent of the Java desktop application. It does **not** use SQLite or run Java in the browser. No data is sent to a server.

## Run the Java desktop application

Requirements: JDK 21 (or JDK 17 with a compatible JavaFX runtime), Maven 3.9+, internet access for initial dependency resolution. JDK 21 is recommended. On a Mac with Homebrew:

```bash
brew install --cask temurin@21
brew install maven
java -version
mvn -version
```

If JDK 21 is already installed but Maven uses another JDK, select it using:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
```

Run from this project folder:

```bash
mvn clean test
mvn javafx:run
```

The desktop application creates a separate SQLite database at `~/.bosea-demo/bosea.db` and seeds six fictional loans when it is empty. It provides a summary dashboard, loan register, search/status filters, loan creation and payment recording. Select a loan row before pressing Record payment. The payment history is automatically updated. Close the window to exit.

## Design

- Java records model loan and payment entities, with integer cents for exact balances.
- JavaFX builds the desktop GUI.
- SQLite stores loan agreements and repayments in two related tables. Prepared statements prevent SQL input from being interpreted as SQL syntax; a trigger blocks overpayments.
- The status is derived from the outstanding balance and local due date.
- Each loan has a principal and a manually specified fixed fee. Contractual total = principal + fixed fee. Remaining balance = total − recorded payments.
- No interest accrual, amortization schedule, authentication, multi-user access, or real-world payment processing.
- Browser data and database data are intentionally independent.

## Test

```bash
node --test tests/model.test.cjs
mvn clean test
```

The five browser model tests cover cents conversion, sample totals, status changes, overpayment rejection, invalid data and future payments. Java JUnit tests cover the model, JDBC persistence, seeded records and repayment lifecycle.

Development validation: browser model tests and Java domain smoke test passed; Loan.java and LoanStore.java compiled using JDK 21. The SQL schema and trigger were exercised with SQLite via Python. Maven/JUnit and the JavaFX GUI need to be run on a machine with Maven and the required dependencies; a real-browser visual test remains outstanding. No test of actual financial operations is implied.

## Structure

| Path | Purpose |
| --- | --- |
| src/main/java/com/michael/bosea/Loan.java | Business rules |
| src/main/java/com/michael/bosea/LoanStore.java | SQLite data access |
| src/main/java/com/michael/bosea/BoseaApp.java | JavaFX interface |
| src/main/resources/app.css | Desktop stylesheet |
| src/test/java/ | JUnit tests |
| docs/ | Static browser demo |
| tests/ | JavaScript tests |

## Publish on GitHub

Create a new repository named `bosea-app`. Commit source files, README, and the browser demo; do not commit databases or real personal data. In GitHub Pages, deploy from the main branch's /docs directory. Add the demo link and source link to the portfolio after testing. The public site demonstrates the workflow in JavaScript, while the repository contains the Java/JavaFX/SQLite desktop implementation.

## Live Demo

[Explore Bosea App](https://kingbruce20.github.io/bosea-app/)

## Application Preview

### Web Dashboard

![Web Dashboard](screenshots/bosea-web.png)

### Loan Register

![Loan Register](screenshots/bosea-register.png)

### JavaFX Desktop Application

![JavaFX Desktop Application](screenshots/bosea-desktop.png)

All displayed loan records are fictional and used for educational purposes.