# AI-Assisted Personal Finance & Budgeting Application

A Java-based personal finance assistant that helps users manage income and expenses, monitor monthly budgets, track savings goals, detect unusual spending, and receive prioritised savings recommendations through transparent, configurable rules.

The application provides both a **console interface** and a **local web interface**, powered by the same domain model and business logic.

> **What does “AI-assisted” mean in this project?**  
> The decision-support features are rule-based and fully explainable. Alerts and recommendations are generated using explicit, configurable rules rather than trained machine-learning models or external AI services. This approach keeps every result understandable, reproducible, and easy to test.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Application Interfaces](#application-interfaces)
- [Architecture](#architecture)
- [Object-Oriented Design](#object-oriented-design)
- [Decision-Support Rules](#decision-support-rules)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Running the Application](#running-the-application)
- [Demonstration Scenarios](#demonstration-scenarios)
- [Testing](#testing)
- [Extensibility](#extensibility)
- [Limitations and Future Improvements](#limitations-and-future-improvements)

---

## Overview

The Personal Finance Assistant is designed to help users organise and better understand their day-to-day finances using manually entered or sample transactions.

Users can:

- Manage a financial account and its transaction history.
- Record income and expenses and categorise transactions.
- Create monthly budgets for spending categories.
- Monitor spending totals and budget usage.
- Define savings goals and track their progress.
- Receive alerts when spending exceeds configurable thresholds or monthly budgets.
- Obtain prioritised recommendations based on budget performance and savings goals.

All monetary values are handled in **Tunisian dinars (TND)** using Java's `BigDecimal` for precise decimal arithmetic. Data is stored in memory during execution; no bank connection, database, or external service is required.

## Features

### 1. Account and Transaction Management

- Record income and expenses.
- Maintain the account balance automatically as transactions are added.
- Keep a transaction history with dates, descriptions, amounts, and categories.
- Distinguish income from expenses through specialised transaction types.
- Categorise transactions manually or using keyword-based rules.

Supported categories:

| Category | Description |
|---|---|
| `SALARY` | Salary and payroll income |
| `FOOD` | Restaurants, groceries, cafés, and food purchases |
| `TRANSPORT` | Public transport, taxis, fuel, and travel |
| `SHOPPING` | Shopping, stores, clothing, and online purchases |
| `OTHER` | Transactions that do not match the defined rules |

### 2. Monthly Budget Management

- Create a monthly spending limit for each category.
- Calculate total spending for a category and month.
- Display the remaining budget and percentage used.
- Identify exceeded budgets.
- Prevent duplicate budgets for the same category and month.

### 3. Savings Goal Tracking

- Define savings goals with target amounts.
- Record additional savings.
- Calculate the amount remaining and progress percentage.
- Identify goals that have already been achieved.

### 4. Spending Analysis and Alerts

- Detect individual expenses above a configurable threshold.
- Support category-specific spending thresholds.
- Identify monthly budgets that have been exceeded.
- Generate explanatory alerts with severity levels.

### 5. Savings Recommendations

The application offers two recommendation approaches:

- **Budget-based recommendations:** identify exceeded budgets and budgets approaching their warning threshold.
- **Goal-based recommendations:** evaluate the user's recent monthly surplus and estimate how long it may take to reach savings goals.

Recommendations are prioritised as `HIGH`, `MEDIUM`, or `LOW`.

---

## Application Interfaces

The application exposes the same underlying finance modules through two entry points.

### Console Interface

`FinanceApplication` provides a menu-driven experience for managing transactions, budgets, savings goals, spending analysis, and recommendations. It also supports demonstration scenarios.

### Local Web Interface

`FinanceServer` provides a browser-based interface served locally at:

**http://localhost:8080**

The web application includes six main sections:

| Section | Purpose |
|---|---|
| Overview | View account balance, total income, total expenses, and spending by category. |
| Transactions | Add income and expenses, select a categorisation mode, and review transaction history. |
| Budgets | Create monthly category budgets and monitor their usage. |
| Goals | Create savings goals, add savings, and track progress. |
| Alerts | Review unusual expenses and exceeded budgets. |
| Advice | Select a recommendation strategy and view generated suggestions. |

The server exposes two API endpoints:

- `GET /api/state` — returns the current application state as JSON.
- `POST /api/action` — processes an action, such as adding a transaction, creating a budget or goal, adding savings, or changing a strategy.

After a successful action, the server returns the updated state so the interface can refresh without reloading the page. Invalid input is rejected with HTTP `400` and an explanatory message.

---

## Architecture

The application follows a modular architecture organised around four core modules, coordinated by the application layer.

| Module | Main responsibilities | Key classes |
|---|---|---|
| Accounts & Transactions | Account management, transaction storage, and categorisation | `Account`, `Transaction`, `IncomeTransaction`, `ExpenseTransaction` |
| Budgets & Goals | Budget management, spending limits, and savings progress | `BudgetManager`, `Budget`, `FinancialGoal` |
| Spending Analysis | Spending calculations, unusual-expense detection, and alerts | `SpendingAnalyzer`, `SpendingAnalysisStrategy`, `SpendingAlert` |
| Recommendations | Evaluate financial activity and generate savings advice | `SavingsAdvisor`, `RecommendationStrategy`, `Recommendation` |

The application layer contains:

- `FinanceApplication` — console entry point.
- `FinanceServer` — local web server and API entry point.
- `FinanceOperations` — shared helper logic used by both entry points.

Both interfaces reuse the same domain objects and business rules. This avoids duplicating core finance logic across the console and web experiences.

### UML Class Diagram

The complete UML class diagram documents the application's classes, interfaces, enumerations, attributes, methods, and relationships.

It illustrates, among other things:

- Inheritance between the abstract `Transaction` class and its concrete subclasses.
- Composition between `Account` and `Transaction`, and between `BudgetManager` and `Budget`.
- Strategy interfaces and their interchangeable implementations.
- Associations and dependencies between services and the strategies they use.

See the project's UML diagram file for the complete design.

---

## Object-Oriented Design

The project applies core object-oriented programming principles to keep the code modular, maintainable, and extensible.

### Encapsulation

Fields are private, constructors validate their inputs, and objects control access to their internal state. For example, `Account.getTransactions()` returns a copy of the transaction list rather than exposing the internal collection. The `Transaction` class is immutable.

### Abstraction and Inheritance

`Transaction` is an abstract class that holds shared transaction data and declares the abstract method `getSignedAmount()`.

- `IncomeTransaction` returns a positive amount.
- `ExpenseTransaction` returns a negative amount.

This avoids duplicating shared transaction logic while allowing each subtype to define its own behaviour.

### Polymorphism

The account updates its balance using `getSignedAmount()` without checking whether a transaction is income or expense:

```java
public void addTransaction(Transaction t) {
    if (t == null) {
        throw new IllegalArgumentException("Transaction must not be null.");
    }

    transactions.add(t);
    balance = balance.add(t.getSignedAmount());
}
```

The same principle is used by the analysis and recommendation services: they work with strategy interfaces rather than depending on specific implementations.

### Interfaces and the Strategy Pattern

Three interfaces isolate rules that may change:

| Interface | Implementations |
|---|---|
| `TransactionCategorizationStrategy` | `ManualCategorizationStrategy`, `RuleBasedCategorizationStrategy` |
| `SpendingAnalysisStrategy` | `ThresholdAnalysis`, `CategoryThresholdAnalysis` |
| `RecommendationStrategy` | `BudgetBasedRecommendationStrategy`, `GoalBasedRecommendationStrategy` |

The active strategy can be replaced at runtime without changing the service that uses it.

### Composition

Composition represents ownership and lifecycle relationships:

- An `Account` owns its transactions.
- A `BudgetManager` owns its budgets.
- The application coordinates the account, budget manager, analyzer, advisor, and savings goals.

### Separation of Responsibilities

Each class has a focused role: domain objects represent financial data, managers handle collections, services coordinate analysis and advice, strategies implement decision rules, and entry points handle user interaction.

### Monetary Precision

`BigDecimal` is used for monetary values instead of floating-point types. Percentage calculations are rounded to two decimal places using `RoundingMode.HALF_UP`.

---

## Decision-Support Rules

The application's alerts and recommendations are generated through explicit rules. The following describes the default behaviour.

### Transaction Categorisation

Two categorisation strategies are available:

- **Manual:** retains the category selected by the user. If no category is provided, the transaction remains `OTHER`.
- **Rule-based:** examines transaction descriptions for keywords.

The default keyword mapping includes:

| Keywords (examples) | Category |
|---|---|
| salary, payroll, wage | `SALARY` |
| restaurant, grocer, cafe, pizza, food | `FOOD` |
| bus, taxi, fuel, metro, train | `TRANSPORT` |
| shop, store, clothes, amazon | `SHOPPING` |
| Any other description | `OTHER` |

A category explicitly selected by the user is preserved. The active strategy is used when the category is left blank.

### Budget Calculations

For a given category and month:

- **Spent** = sum of expenses in that category during that month.
- **Remaining** = budget limit − spent.
- **Usage percentage** = (spent × 100) / budget limit.
- A budget is exceeded only when spending is **strictly greater** than its limit.

Usage percentages are rounded to two decimal places using `HALF_UP`.

### Unusual-Spending Detection

The application supports three types of spending alerts:

| Rule | Condition | Default/configuration |
|---|---|---|
| Threshold analysis | An individual expense is strictly greater than a fixed threshold. | `500 TND` by default; configurable through the strategy constructor. |
| Category-threshold analysis | An expense is strictly greater than the threshold assigned to its category. | Configurable separately for each category. |
| Budget overspending | Total spending for a budget category and month is strictly greater than the budget limit. | Based on the budgets defined by the user. |

Incomes are not flagged as unusual expenses. An expense equal to the threshold is not flagged. The analysis strategy also provides a description explaining why a transaction was flagged.

### Savings Recommendations

Two strategies generate recommendations, which `SavingsAdvisor` sorts from highest to lowest priority.

**Budget-based recommendations**

| Priority | Condition | Recommendation |
|---|---|---|
| `HIGH` | Spending exceeds the budget limit. | Report the overspent amount and suggest reducing spending by approximately that amount next month. |
| `MEDIUM` | Budget usage reaches the warning threshold (80% by default), without exceeding the limit. | Show the remaining amount and encourage planning the remaining purchases. |

The warning threshold is configurable.

**Goal-based recommendations**

The strategy evaluates the most recent month's surplus:

`Monthly surplus = monthly income − monthly expenses`

It then estimates the time required to reach each active savings goal:

`Months needed = ceiling(remaining amount / monthly surplus)`

| Priority | Condition | Recommendation |
|---|---|---|
| `HIGH` | Monthly surplus is zero or negative. | Explain that the goal cannot currently progress and suggest reducing spending. |
| `MEDIUM` | Estimated time to reach the goal is greater than 12 months. | Suggest increasing savings to reach the goal sooner. |
| `LOW` | Estimated time is 12 months or less. | Indicate that the goal is on track and show the estimated time. |

Achieved goals are ignored, and no recommendation is generated when there are no transactions.

---

## Technology Stack

| Technology | Usage |
|---|---|
| Java 17+ | Core application and object-oriented design |
| Maven | Project build and test execution |
| JUnit 5.11.4 | Automated unit and integration tests |
| JDK `HttpServer` | Local web server and HTTP API |
| HTML | Web interface structure |
| CSS | Web interface styling |
| JavaScript | Browser-side interactions and API communication |
| `BigDecimal` | Accurate monetary calculations |

**Runtime dependencies:** None beyond the Java Development Kit. The web server uses the JDK's built-in `HttpServer`.

**Data storage:** In-memory only. Application data is not persisted after the program stops.

---

## Project Structure

The project is organised into source code, tests, and browser-interface files:

```text
.
├── src/                    # Java application source files
├── tests/                  # JUnit test classes and test fixtures
├── web/                    # HTML, CSS, and JavaScript front end
├── pom.xml                 # Maven configuration
├── README.md               # Project documentation
└── ...                     # UML diagram and supporting project files
```

The Java source files are organised around the domain model, strategy implementations, analysis and recommendation services, and application entry points.

---

## Getting Started

### Prerequisites

- **JDK 17 or newer**
- **Apache Maven** (required to run the JUnit test suite)

Check your Java installation:

```bash
java -version
javac -version
```

Check Maven:

```bash
mvn -version
```

### Clone the Repository

```bash
git clone <REPOSITORY_URL>
cd <REPOSITORY_FOLDER>
```

Replace the placeholders with your GitHub repository URL and folder name.

---

## Running the Application

### Option 1: Compile and Run with `javac`

From the project root, compile the Java source files:

**macOS / Linux**

```bash
mkdir -p out
javac -d out src/*.java
```

**Windows PowerShell**

```powershell
New-Item -ItemType Directory -Force out
javac -d out src/*.java
```

### Launch the Console Application

```bash
java -cp out FinanceApplication
```

### Run the Demonstration Scenarios

```bash
java -cp out FinanceApplication --demo
```

The demo option runs three predefined scenarios illustrating budget overspending, spending close to a budget limit combined with an unusual purchase, and savings-goal recommendations.

### Launch the Web Application

```bash
java -cp out FinanceServer
```

Then open:

[http://localhost:8080](http://localhost:8080)

Stop the server with `Ctrl+C`.

### Run the Tests with Maven

```bash
mvn test
```

---

## Demonstration Scenarios

The application includes three demonstration scenarios.

| Scenario | Example input | Expected behaviour |
|---|---|---|
| Budget exceeded | FOOD budget of `300.00 TND`; expenses total `325.00 TND`. | Budget usage reaches `108.33%`; a HIGH budget alert and HIGH recommendation are generated. |
| Budget approaching its limit and unusual purchase | TRANSPORT budget of `100.00 TND`; expenses total `85.00 TND`; a separate purchase of `650.00 TND`. | A MEDIUM budget recommendation reports `15.00 TND` remaining; the `650.00 TND` expense triggers a HIGH alert under the default threshold. |
| Savings goal | Monthly income of `2,000.00 TND`, expenses of `1,710.00 TND`, and a goal with `1,200.00 TND` remaining. | Monthly surplus is `290.00 TND`; the estimated time is 5 months, resulting in a LOW-priority recommendation. |

Run all three using:

```bash
java -cp out FinanceApplication --demo
```

**Note:** Transactions dated in the future are rejected. The report's November 2026 demonstration data should therefore be run on or after the relevant dates.

---

## Testing

The project includes **57 JUnit 5 tests across seven test classes**, as well as **16 standalone runnable checks** in `BudgetAndFinancialGoalTest`.

Run the JUnit suite with:

```bash
mvn test
```

The tests cover:

- Account balances and transaction validation.
- Transaction categorisation.
- Spending totals by category and month.
- Fixed and category-specific unusual-spending thresholds.
- Budget calculations and exceeded-budget boundaries.
- Budget-based and goal-based recommendation rules.
- Recommendation priorities and sorting.
- Strategy replacement at runtime.
- Integration scenarios and empty-input behaviour.
- Invalid values, duplicate budgets, and decimal precision.

Important boundary cases are explicitly tested: an expense exactly equal to the unusual-spending threshold is not flagged, and a budget used exactly up to its limit is not considered exceeded.

---

## Extensibility

The Strategy pattern makes it possible to introduce new decision rules without modifying the core analysis or recommendation services.

For example, a new spending-analysis strategy can implement:

```java
public interface SpendingAnalysisStrategy {
    boolean isUnusual(Transaction transaction);
    String describe(Transaction transaction);
}
```

It can then be activated through the analyzer:

```java
spendingAnalyzer.setAnalysisStrategy(
    new RelativeThresholdAnalysis(
        new BigDecimal("2000"),
        new BigDecimal("0.30")
    )
);
```

The same extension approach applies to:

- **Transaction categorisation:** implement `TransactionCategorizationStrategy`.
- **Spending analysis:** implement `SpendingAnalysisStrategy`.
- **Savings recommendations:** implement `RecommendationStrategy`.

This design follows the **Open/Closed Principle**: the application is open to new strategies while keeping existing services and domain classes closed to unnecessary modification.

---

## Limitations and Future Improvements

The current implementation intentionally keeps the application lightweight and self-contained.

Current limitations:

- Data is stored in memory and is lost when the application stops.
- The application uses a single account.
- Transactions are entered manually or supplied through demonstration data.
- Decision support relies on predefined rules; no trained machine-learning model or external AI service is integrated.
- Threshold-based anomaly detection may flag legitimate large purchases and may not detect patterns formed by many small transactions.

Potential future improvements include:

- Persisting financial data using a file-based or relational database.
- Supporting multiple accounts.
- Introducing statistical anomaly-detection strategies.
- Adding further categorisation and recommendation strategies.
- Expanding the analysis of spending patterns over time.

---

*Built with Java, object-oriented design, and explainable financial decision-support rules.*
