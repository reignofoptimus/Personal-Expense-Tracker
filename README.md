# Personal-Expense-Tracker


# Personal Expense Tracker

## A Java + SQL (SQLite) Console Application

---

## 1. Introduction

Managing personal finances is a fundamental life skill, yet many individuals struggle to track their daily expenditures effectively. Without a proper system in place, it becomes difficult to understand spending patterns, identify unnecessary expenses, and make informed financial decisions. The **Personal Expense Tracker** is a console-based application developed using **Java** and **SQL (SQLite)** that addresses this need by providing users with a simple yet powerful tool to record, organize, analyze, and manage their daily expenses.

This project was developed as a demonstration of practical programming skills, combining the power of Java's object-oriented programming capabilities with SQL's robust data management features. The application operates entirely through a command-line interface, making it lightweight, portable, and easy to use without requiring any graphical user interface framework or web server. It uses an embedded SQLite database, which means the entire database is stored as a single file on the user's machine — no external database server installation or configuration is needed.

The project showcases real-world software development practices including secure database interactions through parameterized queries, proper exception handling for robustness, modular code architecture for maintainability, and formatted output for a professional user experience.

---

## 2. Problem Statement

In everyday life, people spend money across various categories such as food, transportation, shopping, entertainment, and utility bills. Without a tracking mechanism, it is nearly impossible to recall how much was spent on what, when, and why. This lack of visibility into personal spending habits can lead to overspending, failure to save, and poor financial planning.

The problem this project solves is straightforward: **How can an individual efficiently record, categorize, and analyze their daily expenses using a simple, offline application?**

Existing solutions such as mobile apps and web-based tools often require internet connectivity, user accounts, subscriptions, or complex setups. This project provides a **zero-dependency, offline, single-file solution** that anyone with a Java runtime can use immediately.

---

## 3. Objectives

The primary objectives of this project are:

1. **To develop a functional expense tracking application** that allows users to add, view, update, and delete expense records through an interactive console menu.

2. **To demonstrate proficiency in Java programming** by utilizing core concepts such as JDBC connectivity, exception handling, modular method design, Scanner-based input handling, formatted string output, and switch-case control flow.

3. **To demonstrate proficiency in SQL** by implementing a well-designed database schema and writing queries that cover all CRUD operations (Create, Read, Update, Delete), aggregate functions (SUM, COUNT, AVG, MAX), grouping (GROUP BY), filtering (WHERE), sorting (ORDER BY), and string functions (SUBSTR, LOWER).

4. **To implement secure coding practices** by using PreparedStatement for all queries involving user input, thereby preventing SQL injection attacks.

5. **To generate meaningful financial reports** including category-wise spending summaries and monthly expenditure reports that help users understand their spending patterns.

6. **To build a portable, lightweight application** that requires no external database server, no internet connection, and can run on any system with Java installed.

---

## 4. Technologies Used

### 4.1 Java (JDK 17+)

Java is a widely-used, platform-independent, object-oriented programming language. In this project, Java serves as the primary programming language responsible for:

- **Application logic**: Menu-driven user interface, input validation, and flow control
- **Database connectivity**: Using JDBC (Java Database Connectivity) API to connect to and interact with the SQLite database
- **Data presentation**: Formatting query results into readable, tabular console output
- **Error handling**: Comprehensive try-catch blocks to handle SQL exceptions, number format exceptions, and other runtime errors

Key Java features and APIs used:
- `java.sql.Connection` — Establishing database connections
- `java.sql.DriverManager` — Managing database driver and connection URL
- `java.sql.Statement` — Executing static SQL queries
- `java.sql.PreparedStatement` — Executing parameterized SQL queries safely
- `java.sql.ResultSet` — Iterating over query result sets
- `java.util.Scanner` — Reading user input from the console
- `String.format()` and `System.out.printf()` — Formatted output
- Text blocks (triple-quoted strings) — Writing clean, multi-line SQL queries
- Switch expressions with arrow syntax — Modern, clean control flow

### 4.2 SQL (Structured Query Language)

SQL is the standard language for managing and manipulating relational databases. In this project, SQL is used for:

- **Schema definition**: Creating the expenses table with appropriate columns, data types, and constraints
- **Data manipulation**: Inserting new records, updating existing records, and deleting records
- **Data retrieval**: Selecting records with filtering, sorting, and conditional logic
- **Data analysis**: Aggregating data using functions like SUM, COUNT, AVG, and MAX with GROUP BY clauses
- **String manipulation**: Using SUBSTR and LOWER functions for date extraction and case-insensitive comparison

### 4.3 SQLite

SQLite is a self-contained, serverless, zero-configuration, transactional SQL database engine. It is the most widely deployed database engine in the world. In this project, SQLite was chosen because:

- **No server required**: The entire database is stored in a single file (`expenses.db`)
- **Zero configuration**: No installation, setup, or administration needed
- **Portable**: The database file can be copied and moved between systems
- **Lightweight**: Minimal memory and disk footprint
- **JDBC compatible**: SQLite has a mature JDBC driver (`sqlite-jdbc`) that integrates seamlessly with Java

### 4.4 SQLite JDBC Driver

The `sqlite-jdbc` library (by Xerial) provides the JDBC driver that enables Java applications to connect to SQLite databases. It bundles the native SQLite engine within the JAR file, so no separate SQLite installation is needed on the host machine.

---

## 5. System Architecture

The application follows a simple **single-tier architecture** where the user interface, business logic, and data storage all reside within a single Java file. While this is a simplified architecture, the code is organized into logical sections that mirror a proper layered design:

```
┌─────────────────────────────────────────────────┐
│              USER (Console Input/Output)         │
├─────────────────────────────────────────────────┤
│           PRESENTATION LAYER                     │
│   - showMenu() — displays menu options           │
│   - printTableHeader/Row/Footer() — formats      │
│     query results into readable tables           │
├─────────────────────────────────────────────────┤
│           BUSINESS LOGIC LAYER                   │
│   - addExpense() — validates and inserts data    │
│   - viewAllExpenses() — retrieves all records    │
│   - viewByCategory() — filters by category       │
│   - viewSpendingSummary() — aggregation logic    │
│   - viewMonthlyReport() — date-based grouping    │
│   - updateExpense() — modifies existing records  │
│   - deleteExpense() — removes records            │
├─────────────────────────────────────────────────┤
│           DATA ACCESS LAYER                      │
│   - connectDatabase() — establishes DB connection│
│   - createTable() — initializes schema           │
│   - PreparedStatement / Statement — executes SQL │
│   - ResultSet — processes query results          │
├─────────────────────────────────────────────────┤
│           DATABASE (SQLite)                       │
│   - expenses.db file                             │
│   - expenses table                               │
└─────────────────────────────────────────────────┘
```

### Data Flow

1. The user launches the application, which connects to the SQLite database
2. The table is created if it doesn't exist (idempotent initialization)
3. The main menu loop presents options to the user
4. Based on user selection, the appropriate method is called
5. The method collects any required input, constructs a SQL query, executes it, and displays the results
6. The loop continues until the user chooses to exit
7. On exit, the database connection is closed gracefully

---

## 6. Database Design

### 6.1 Table Structure

The application uses a single table named `expenses` with the following schema:

| Column Name    | Data Type | Constraints                  | Description                          |
|----------------|-----------|------------------------------|--------------------------------------|
| `id`           | INTEGER   | PRIMARY KEY, AUTOINCREMENT   | Unique identifier for each expense   |
| `category`     | TEXT      | NOT NULL                     | Category of expense (e.g., Food)     |
| `amount`       | REAL      | NOT NULL                     | Monetary amount spent                |
| `expense_date` | TEXT      | NOT NULL                     | Date of expense (YYYY-MM-DD format)  |
| `description`  | TEXT      | (nullable)                   | Optional description of the expense  |

### 6.2 Schema Creation SQL

```sql
CREATE TABLE IF NOT EXISTS expenses (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    category    TEXT    NOT NULL,
    amount      REAL    NOT NULL,
    expense_date TEXT   NOT NULL,
    description TEXT
);
```

### 6.3 Design Decisions

- **AUTOINCREMENT**: Ensures each expense has a unique, automatically generated ID that never reuses deleted IDs
- **TEXT for dates**: SQLite does not have a native DATE type; storing dates as TEXT in YYYY-MM-DD format allows lexicographic sorting and SUBSTR-based extraction
- **REAL for amount**: Provides floating-point precision for monetary values
- **Nullable description**: Not every expense needs a detailed description, so this field is optional
- **IF NOT EXISTS**: Makes table creation idempotent — the application can be restarted any number of times without errors

---

## 7. Module-Wise Description

### 7.1 Database Connection Module

**Method**: `connectDatabase()`

This module establishes a connection to the SQLite database using JDBC. The `DriverManager.getConnection()` method takes the database URL (`jdbc:sqlite:expenses.db`) and returns a `Connection` object. If the database file doesn't exist, SQLite automatically creates it. If the connection fails (e.g., due to file permission issues), the application prints an error message and terminates using `System.exit(1)`.

**SQL Concept**: Database connectivity and connection management.

**Java Concept**: JDBC API, DriverManager, Connection interface, exception handling.

---

### 7.2 Table Initialization Module

**Method**: `createTable()`

This module executes a `CREATE TABLE IF NOT EXISTS` statement to set up the database schema. It uses a `Statement` object since the query contains no user input and is static. The text block feature (`"""..."""`) is used to write the multi-line SQL query cleanly within the Java code.

**SQL Concepts**: DDL (Data Definition Language), CREATE TABLE, data types, constraints (PRIMARY KEY, AUTOINCREMENT, NOT NULL).

**Java Concepts**: Statement interface, `execute()` method, try-with-resources for automatic resource cleanup.

---

### 7.3 Add Expense Module

**Method**: `addExpense()`

This is the **CREATE** operation of CRUD. It prompts the user to enter:
- **Category**: The type of expense (Food, Transport, Shopping, Bills, Entertainment, Other)
- **Amount**: The monetary value spent
- **Date**: The date of the expense in YYYY-MM-DD format
- **Description**: An optional note about the expense

The method validates the amount input (catches `NumberFormatException` if the user enters non-numeric text) and then constructs an `INSERT INTO` query using a `PreparedStatement`. The four values are set using `setString()` and `setDouble()` methods, and the query is executed using `executeUpdate()`.

**SQL Query Used**:
```sql
INSERT INTO expenses (category, amount, expense_date, description) VALUES (?, ?, ?, ?)
```

**SQL Concepts**: DML (Data Manipulation Language), INSERT INTO, parameterized values.

**Java Concepts**: PreparedStatement, parameter binding (`setString`, `setDouble`), `executeUpdate()`, input validation, NumberFormatException handling.

---

### 7.4 View All Expenses Module

**Method**: `viewAllExpenses()`

This is the **READ** operation of CRUD. It executes a `SELECT *` query to retrieve all records from the expenses table, ordered by date in descending order (most recent first). The results are displayed in a formatted table using helper methods (`printTableHeader`, `printExpenseRow`, `printTableFooter`).

**SQL Query Used**:
```sql
SELECT * FROM expenses ORDER BY expense_date DESC
```

**SQL Concepts**: SELECT statement, wildcard (*), ORDER BY clause, DESC sorting.

**Java Concepts**: Statement interface, ResultSet iteration with `while(rs.next())`, `getString()`, `getDouble()`, `getInt()` for column value retrieval, formatted output with `printf`.

---

### 7.5 View by Category Module

**Method**: `viewByCategory()`

This is a **filtered READ** operation. It prompts the user for a category name and retrieves only those expenses that match. The `LOWER()` SQL function is applied to both the stored category and the user input to ensure case-insensitive matching (e.g., "food" matches "Food").

**SQL Query Used**:
```sql
SELECT * FROM expenses WHERE LOWER(category) = LOWER(?) ORDER BY expense_date DESC
```

**SQL Concepts**: WHERE clause for filtering, LOWER() string function for case-insensitive comparison, parameterized queries.

**Java Concepts**: PreparedStatement with parameter binding, conditional result display.

---

### 7.6 Spending Summary Module

**Method**: `viewSpendingSummary()`

This is the most analytically rich module. It generates a category-wise summary showing:
- **Total transactions** per category (COUNT)
- **Total amount spent** per category (SUM)
- **Average spending** per category (AVG)
- **Maximum single expense** per category (MAX)
- **Grand total** across all categories

**SQL Query Used**:
```sql
SELECT category,
       COUNT(*) AS total_transactions,
       SUM(amount) AS total_spent,
       AVG(amount) AS avg_spent,
       MAX(amount) AS max_spent
FROM expenses
GROUP BY category
ORDER BY total_spent DESC
```

**SQL Concepts**: Aggregate functions (COUNT, SUM, AVG, MAX), GROUP BY clause for grouping, column aliases with AS keyword, ORDER BY with aggregate result.

**Java Concepts**: ResultSet column access by alias name, accumulating grand total in a loop variable, formatted multi-column table output.

---

### 7.7 Monthly Report Module

**Method**: `viewMonthlyReport()`

This module generates a month-wise spending report. Since SQLite stores dates as text strings in YYYY-MM-DD format, the `SUBSTR()` function extracts the first 7 characters (YYYY-MM) to group expenses by month.

**SQL Query Used**:
```sql
SELECT SUBSTR(expense_date, 1, 7) AS month,
       COUNT(*) AS total_transactions,
       SUM(amount) AS total_spent
FROM expenses
GROUP BY month
ORDER BY month DESC
```

**SQL Concepts**: SUBSTR() string function for date extraction, GROUP BY with derived column, aggregate functions on grouped data, column aliasing.

**Java Concepts**: ResultSet processing, formatted report output.

---

### 7.8 Update Expense Module

**Method**: `updateExpense()`

This is the **UPDATE** operation of CRUD. It first displays all expenses (reusing `viewAllExpenses()`) so the user can see the IDs. The user enters the ID of the expense to modify, the new amount, and optionally a new description. The method dynamically constructs the SQL query based on whether a new description was provided.

**SQL Queries Used**:
```sql
-- When only amount is updated:
UPDATE expenses SET amount = ? WHERE id = ?

-- When both amount and description are updated:
UPDATE expenses SET amount = ?, description = ? WHERE id = ?
```

**SQL Concepts**: UPDATE statement, SET clause for specifying new values, WHERE clause for targeting specific records.

**Java Concepts**: Conditional query construction, PreparedStatement with variable parameter count, `executeUpdate()` return value to check affected rows.

---

### 7.9 Delete Expense Module

**Method**: `deleteExpense()`

This is the **DELETE** operation of CRUD. It displays all expenses, asks the user for the ID to delete, and executes a `DELETE` query. The return value of `executeUpdate()` indicates whether a record was actually deleted (returns number of affected rows).

**SQL Query Used**:
```sql
DELETE FROM expenses WHERE id = ?
```

**SQL Concepts**: DELETE statement, WHERE clause for targeted deletion.

**Java Concepts**: PreparedStatement parameter binding, checking `executeUpdate()` return value for operation confirmation.

---

### 7.10 Menu and Main Module

**Methods**: `showMenu()`, `main()`

The `showMenu()` method displays a visually styled menu using Unicode box-drawing characters (╔, ║, ╚, ═). The `main()` method orchestrates the entire application:

1. Prints the application banner
2. Calls `connectDatabase()` to establish the database connection
3. Calls `createTable()` to ensure the schema exists
4. Enters a `while(running)` loop that repeatedly shows the menu and processes user choices
5. Uses a switch expression with arrow syntax for clean case handling
6. On exit, closes the database connection and scanner

**Java Concepts**: Main method as entry point, while loop for menu-driven programming, switch expression (Java 14+ feature), boolean flag for loop control, resource cleanup in finally-equivalent logic.

---

## 8. SQL Queries Summary

The following table summarizes all SQL operations performed in the project:

| Operation          | SQL Type   | Key Clauses/Functions Used                          |
|--------------------|------------|-----------------------------------------------------|
| Create Table       | DDL        | CREATE TABLE, IF NOT EXISTS, PRIMARY KEY, AUTOINCREMENT, NOT NULL |
| Add Expense        | DML/INSERT | INSERT INTO, VALUES, parameterized placeholders (?) |
| View All           | DQL/SELECT | SELECT *, ORDER BY, DESC                           |
| View by Category   | DQL/SELECT | SELECT, WHERE, LOWER(), ORDER BY                   |
| Spending Summary   | DQL/SELECT | SELECT, COUNT(), SUM(), AVG(), MAX(), GROUP BY, ORDER BY, AS |
| Monthly Report     | DQL/SELECT | SELECT, SUBSTR(), COUNT(), SUM(), GROUP BY, ORDER BY, AS |
| Update Expense     | DML/UPDATE | UPDATE, SET, WHERE                                  |
| Delete Expense     | DML/DELETE | DELETE, WHERE                                       |

---

## 9. Java Concepts Applied

| Concept                  | Where Applied                                           |
|--------------------------|---------------------------------------------------------|
| JDBC Connectivity        | connectDatabase() — DriverManager, Connection           |
| PreparedStatement        | addExpense(), viewByCategory(), deleteExpense(), updateExpense() |
| Statement                | createTable(), viewAllExpenses(), viewSpendingSummary()  |
| ResultSet                | All view/report methods — iterating with next()         |
| Exception Handling       | Every database method — try-catch for SQLException      |
| Input Validation         | addExpense(), updateExpense() — NumberFormatException    |
| Try-with-resources       | All statement/resultset blocks — automatic closing      |
| Scanner                  | All input methods — reading from System.in              |
| String Formatting        | printf(), String.format() — formatted table output      |
| Text Blocks              | createTable(), viewSpendingSummary() — multi-line SQL   |
| Switch Expressions       | main() — arrow-style case handling                      |
| Modular Design           | 10+ separate methods for different operations           |
| Unicode Characters       | showMenu() — box-drawing characters for UI              |
| Boolean Flag Control     | main() — running flag for loop termination              |
| Resource Cleanup         | main() — closing Connection and Scanner on exit         |

---

## 10. Security Considerations

### 10.1 SQL Injection Prevention

The most critical security measure in this project is the use of **PreparedStatement** for all queries that involve user input. Instead of concatenating user input directly into SQL strings (which is vulnerable to SQL injection), parameterized queries use `?` placeholders:

```java
// UNSAFE (vulnerable to SQL injection):
String sql = "SELECT * FROM expenses WHERE category = '" + userInput + "'";

// SAFE (used in this project):
String sql = "SELECT * FROM expenses WHERE category = ?";
PreparedStatement pstmt = connection.prepareStatement(sql);
pstmt.setString(1, userInput);
```

### 10.2 Input Validation

All numeric inputs are wrapped in try-catch blocks for `NumberFormatException`, preventing the application from crashing when users enter non-numeric values for amounts or IDs.

### 10.3 Graceful Error Handling

Every database operation is enclosed in try-catch blocks that catch `SQLException`. Instead of exposing stack traces to the user, friendly error messages are displayed with the `[ERROR]` prefix, and the application continues running.

---

## 11. Sample Execution

```
========================================
  Personal Expense Tracker v1.0
  Java + SQL (SQLite) Application
========================================

[INFO] Connected to database successfully.
[INFO] Expenses table is ready.

╔══════════════════════════════════════╗
║    PERSONAL EXPENSE TRACKER          ║
╠══════════════════════════════════════╣
║  1. Add New Expense                  ║
║  2. View All Expenses                ║
║  3. View Expenses by Category        ║
║  4. Spending Summary                 ║
║  5. Monthly Report                   ║
║  6. Update an Expense                ║
║  7. Delete an Expense                ║
║  8. Exit                             ║
╚══════════════════════════════════════╝
Choose an option (1-8): 1

===== ADD NEW EXPENSE =====
Enter category (Food/Transport/Shopping/Bills/Entertainment/Other): Food
Enter amount (₹): 250.00
Enter date (YYYY-MM-DD): 2026-05-17
Enter description: Lunch at restaurant
[SUCCESS] Expense added successfully!

Choose an option (1-8): 2

===== ALL EXPENSES =====
+------+----------------+------------+--------------+--------------------------+
| ID   | Category       | Amount(₹)  | Date         | Description              |
+------+----------------+------------+--------------+--------------------------+
| 1    | Food           | 250.00     | 2026-05-17   | Lunch at restaurant      |
+------+----------------+------------+--------------+--------------------------+

Choose an option (1-8): 4

===== SPENDING SUMMARY BY CATEGORY =====
+----------------+--------------+--------------+--------------+--------------+
| Category       | Transactions | Total (₹)   | Average (₹)  | Max (₹)     |
+----------------+--------------+--------------+--------------+--------------+
| Food           | 1            | 250.00       | 250.00       | 250.00       |
+----------------+--------------+--------------+--------------+--------------+
  GRAND TOTAL: ₹250.00
```

---

## 12. How to Compile and Run

### Prerequisites
- Java Development Kit (JDK) 17 or higher installed
- SQLite JDBC driver JAR file (`sqlite-jdbc-3.x.x.jar`)

### Steps

```bash
# Step 1: Download the SQLite JDBC driver
# From: https://github.com/xerial/sqlite-jdbc/releases

# Step 2: Place the JAR file in the same directory as the Java file

# Step 3: Compile the Java file
javac PersonalExpenseTracker.java

# Step 4: Run the application (Windows)
java -cp ".;sqlite-jdbc-3.46.1.3.jar" PersonalExpenseTracker

# Step 4 (Alternative): Run the application (Linux/Mac)
java -cp ".:sqlite-jdbc-3.46.1.3.jar" PersonalExpenseTracker
```

### Notes
- The database file `expenses.db` will be automatically created in the current directory on first run
- All data persists between sessions (stored in the `expenses.db` file)
- No internet connection is required

---

## 13. Limitations

1. **No GUI**: The application uses a text-based console interface, which may not be intuitive for non-technical users.
2. **No date validation**: The application accepts any text as a date; it does not verify that the entered date is in valid YYYY-MM-DD format.
3. **No multi-user support**: The application is designed for single-user, local use only.
4. **No data export**: There is no built-in feature to export data to CSV, PDF, or other formats.
5. **Single table design**: All data resides in one table; a more complex application might benefit from separate tables for categories, users, and budgets.
6. **No budget tracking**: The application tracks expenses but does not allow users to set budgets or receive warnings when overspending.

---

## 14. Future Enhancements

The following features could be added to extend the application:

1. **Date validation**: Validate that entered dates conform to the YYYY-MM-DD format using `LocalDate.parse()`.
2. **Budget management**: Allow users to set monthly budgets per category and receive alerts when approaching or exceeding limits.
3. **Data export**: Export expense data to CSV or Excel format for external analysis.
4. **Graphical User Interface**: Migrate from console to JavaFX or Swing for a visual interface with charts and graphs.
5. **Search functionality**: Search expenses by description keyword or date range.
6. **Recurring expenses**: Allow users to set up recurring expenses (e.g., monthly rent, subscriptions).
7. **Multiple users**: Add user authentication and separate expense tracking per user.
8. **Data backup and restore**: Implement database backup and restore functionality.
9. **Income tracking**: Track income alongside expenses to show net savings.
10. **Pie charts and bar graphs**: Visual representation of spending distribution using a charting library.

---

## 15. Conclusion

The Personal Expense Tracker is a practical, functional application that demonstrates the effective integration of Java programming with SQL database management. By building this project, I gained hands-on experience in the complete lifecycle of a data-driven application — from designing a database schema and establishing connections to performing complex queries and presenting results to end users.

The project successfully implements all four CRUD operations (Create, Read, Update, Delete), advanced SQL features (aggregate functions, grouping, sorting, string functions), and secure coding practices (parameterized queries, exception handling, input validation). The modular code structure ensures readability and maintainability, while the formatted console output provides a professional user experience.

This project reinforced my understanding of how Java and SQL work together in real-world applications, a skill set that is directly applicable to enterprise software development, backend services, and data management systems used across industries.

---

*Project developed using Java 17+ and SQLite 3.x*
*Single-file implementation: PersonalExpenseTracker.java*
