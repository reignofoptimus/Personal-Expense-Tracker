import java.sql.*;
import java.util.Scanner;

/**
 * Personal Expense Tracker
 * A simple console-based application to manage daily expenses.
 * Uses Java (JDBC) + SQLite for database operations.
 * 
 * Features:
 * - Add new expenses with category, amount, date, and description
 * - View all expenses
 * - View expenses filtered by category
 * - View total spending summary by category
 * - Delete an expense record
 * - View monthly spending report
 */
public class PersonalExpenseTracker {

    // SQLite database connection URL (creates file in current directory)
    private static final String DB_URL = "jdbc:sqlite:expenses.db";
    private static Connection connection;
    private static Scanner scanner = new Scanner(System.in);

    // ========================= DATABASE SETUP =========================

    /**
     * Establishes connection to the SQLite database.
     * Creates the database file if it doesn't exist.
     */
    public static void connectDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("[INFO] Connected to database successfully.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Database connection failed: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Creates the 'expenses' table if it doesn't already exist.
     * SQL: CREATE TABLE with columns for id, category, amount, date, and description.
     */
    public static void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS expenses (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    category    TEXT    NOT NULL,
                    amount      REAL    NOT NULL,
                    expense_date TEXT   NOT NULL,
                    description TEXT
                );
                """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("[INFO] Expenses table is ready.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Table creation failed: " + e.getMessage());
        }
    }

    // ========================= CRUD OPERATIONS =========================

    /**
     * INSERT operation - Adds a new expense record to the database.
     * Uses PreparedStatement to prevent SQL injection.
     */
    public static void addExpense() {
        System.out.println("\n===== ADD NEW EXPENSE =====");

        System.out.print("Enter category (Food/Transport/Shopping/Bills/Entertainment/Other): ");
        String category = scanner.nextLine().trim();

        System.out.print("Enter amount (₹): ");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid amount. Please enter a number.");
            return;
        }

        System.out.print("Enter date (YYYY-MM-DD): ");
        String date = scanner.nextLine().trim();

        System.out.print("Enter description: ");
        String description = scanner.nextLine().trim();

        // SQL INSERT using PreparedStatement (parameterized query)
        String sql = "INSERT INTO expenses (category, amount, expense_date, description) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, category);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, date);
            pstmt.setString(4, description);
            pstmt.executeUpdate();
            System.out.println("[SUCCESS] Expense added successfully!");
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to add expense: " + e.getMessage());
        }
    }

    /**
     * SELECT operation - Retrieves and displays all expense records.
     * Uses Statement and ResultSet to fetch data.
     */
    public static void viewAllExpenses() {
        System.out.println("\n===== ALL EXPENSES =====");
        String sql = "SELECT * FROM expenses ORDER BY expense_date DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            printTableHeader();
            boolean hasRecords = false;

            while (rs.next()) {
                hasRecords = true;
                printExpenseRow(rs);
            }

            if (!hasRecords) {
                System.out.println("  No expenses found. Start by adding one!");
            }
            printTableFooter();

        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to retrieve expenses: " + e.getMessage());
        }
    }

    /**
     * SELECT with WHERE clause - Filters expenses by category.
     * Demonstrates parameterized queries for safe filtering.
     */
    public static void viewByCategory() {
        System.out.println("\n===== VIEW BY CATEGORY =====");
        System.out.print("Enter category to filter: ");
        String category = scanner.nextLine().trim();

        // SQL SELECT with WHERE clause using PreparedStatement
        String sql = "SELECT * FROM expenses WHERE LOWER(category) = LOWER(?) ORDER BY expense_date DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();

            printTableHeader();
            boolean hasRecords = false;

            while (rs.next()) {
                hasRecords = true;
                printExpenseRow(rs);
            }

            if (!hasRecords) {
                System.out.println("  No expenses found for category: " + category);
            }
            printTableFooter();

        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to filter expenses: " + e.getMessage());
        }
    }

    /**
     * AGGREGATE functions - Uses SUM and GROUP BY to show spending summary.
     * Demonstrates SQL aggregation and grouping.
     */
    public static void viewSpendingSummary() {
        System.out.println("\n===== SPENDING SUMMARY BY CATEGORY =====");

        // SQL with aggregate function SUM() and GROUP BY clause
        String sql = """
                SELECT category, 
                       COUNT(*) AS total_transactions, 
                       SUM(amount) AS total_spent,
                       AVG(amount) AS avg_spent,
                       MAX(amount) AS max_spent
                FROM expenses 
                GROUP BY category 
                ORDER BY total_spent DESC
                """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("+" + "-".repeat(16) + "+" + "-".repeat(14) + "+" 
                             + "-".repeat(14) + "+" + "-".repeat(14) + "+" + "-".repeat(14) + "+");
            System.out.printf("| %-14s | %-12s | %-12s | %-12s | %-12s |%n",
                    "Category", "Transactions", "Total (₹)", "Average (₹)", "Max (₹)");
            System.out.println("+" + "-".repeat(16) + "+" + "-".repeat(14) + "+" 
                             + "-".repeat(14) + "+" + "-".repeat(14) + "+" + "-".repeat(14) + "+");

            double grandTotal = 0;
            boolean hasRecords = false;

            while (rs.next()) {
                hasRecords = true;
                String category = rs.getString("category");
                int count = rs.getInt("total_transactions");
                double total = rs.getDouble("total_spent");
                double avg = rs.getDouble("avg_spent");
                double max = rs.getDouble("max_spent");
                grandTotal += total;

                System.out.printf("| %-14s | %-12d | %-12.2f | %-12.2f | %-12.2f |%n",
                        category, count, total, avg, max);
            }

            System.out.println("+" + "-".repeat(16) + "+" + "-".repeat(14) + "+" 
                             + "-".repeat(14) + "+" + "-".repeat(14) + "+" + "-".repeat(14) + "+");

            if (hasRecords) {
                System.out.printf("  GRAND TOTAL: ₹%.2f%n", grandTotal);
            } else {
                System.out.println("  No expenses recorded yet.");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to generate summary: " + e.getMessage());
        }
    }

    /**
     * Monthly report - Uses SQL date functions and GROUP BY for monthly analysis.
     * Demonstrates SUBSTR function for date extraction.
     */
    public static void viewMonthlyReport() {
        System.out.println("\n===== MONTHLY SPENDING REPORT =====");

        // SQL using SUBSTR to extract year-month from date string
        String sql = """
                SELECT SUBSTR(expense_date, 1, 7) AS month,
                       COUNT(*) AS total_transactions,
                       SUM(amount) AS total_spent
                FROM expenses
                GROUP BY month
                ORDER BY month DESC
                """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("+" + "-".repeat(14) + "+" + "-".repeat(16) + "+" + "-".repeat(16) + "+");
            System.out.printf("| %-12s | %-14s | %-14s |%n", "Month", "Transactions", "Total Spent(₹)");
            System.out.println("+" + "-".repeat(14) + "+" + "-".repeat(16) + "+" + "-".repeat(16) + "+");

            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                System.out.printf("| %-12s | %-14d | %-14.2f |%n",
                        rs.getString("month"),
                        rs.getInt("total_transactions"),
                        rs.getDouble("total_spent"));
            }

            System.out.println("+" + "-".repeat(14) + "+" + "-".repeat(16) + "+" + "-".repeat(16) + "+");

            if (!hasRecords) {
                System.out.println("  No monthly data available.");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to generate monthly report: " + e.getMessage());
        }
    }

    /**
     * DELETE operation - Removes an expense record by its ID.
     * Uses PreparedStatement with WHERE clause.
     */
    public static void deleteExpense() {
        System.out.println("\n===== DELETE EXPENSE =====");
        viewAllExpenses();

        System.out.print("Enter the ID of the expense to delete: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid ID.");
            return;
        }

        // SQL DELETE with WHERE clause
        String sql = "DELETE FROM expenses WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("[SUCCESS] Expense deleted successfully!");
            } else {
                System.out.println("[INFO] No expense found with ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to delete expense: " + e.getMessage());
        }
    }

    /**
     * UPDATE operation - Modifies the amount of an existing expense.
     * Demonstrates SQL UPDATE with SET and WHERE clauses.
     */
    public static void updateExpense() {
        System.out.println("\n===== UPDATE EXPENSE =====");
        viewAllExpenses();

        System.out.print("Enter the ID of the expense to update: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid ID.");
            return;
        }

        System.out.print("Enter new amount (₹): ");
        double newAmount;
        try {
            newAmount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid amount.");
            return;
        }

        System.out.print("Enter new description (or press Enter to keep existing): ");
        String newDesc = scanner.nextLine().trim();

        // SQL UPDATE with SET and WHERE clauses
        String sql;
        if (newDesc.isEmpty()) {
            sql = "UPDATE expenses SET amount = ? WHERE id = ?";
        } else {
            sql = "UPDATE expenses SET amount = ?, description = ? WHERE id = ?";
        }

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, newAmount);
            if (newDesc.isEmpty()) {
                pstmt.setInt(2, id);
            } else {
                pstmt.setString(2, newDesc);
                pstmt.setInt(3, id);
            }

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("[SUCCESS] Expense updated successfully!");
            } else {
                System.out.println("[INFO] No expense found with ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to update expense: " + e.getMessage());
        }
    }

    // ========================= HELPER METHODS =========================

    private static void printTableHeader() {
        System.out.println("+" + "-".repeat(6) + "+" + "-".repeat(16) + "+" 
                         + "-".repeat(12) + "+" + "-".repeat(14) + "+" + "-".repeat(26) + "+");
        System.out.printf("| %-4s | %-14s | %-10s | %-12s | %-24s |%n",
                "ID", "Category", "Amount(₹)", "Date", "Description");
        System.out.println("+" + "-".repeat(6) + "+" + "-".repeat(16) + "+" 
                         + "-".repeat(12) + "+" + "-".repeat(14) + "+" + "-".repeat(26) + "+");
    }

    private static void printExpenseRow(ResultSet rs) throws SQLException {
        System.out.printf("| %-4d | %-14s | %-10.2f | %-12s | %-24s |%n",
                rs.getInt("id"),
                rs.getString("category"),
                rs.getDouble("amount"),
                rs.getString("expense_date"),
                rs.getString("description"));
    }

    private static void printTableFooter() {
        System.out.println("+" + "-".repeat(6) + "+" + "-".repeat(16) + "+" 
                         + "-".repeat(12) + "+" + "-".repeat(14) + "+" + "-".repeat(26) + "+");
    }

    /**
     * Displays the main menu and handles user input.
     */
    public static void showMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║    PERSONAL EXPENSE TRACKER          ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Add New Expense                  ║");
        System.out.println("║  2. View All Expenses                ║");
        System.out.println("║  3. View Expenses by Category        ║");
        System.out.println("║  4. Spending Summary                 ║");
        System.out.println("║  5. Monthly Report                   ║");
        System.out.println("║  6. Update an Expense                ║");
        System.out.println("║  7. Delete an Expense                ║");
        System.out.println("║  8. Exit                             ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("Choose an option (1-8): ");
    }

    // ========================= MAIN METHOD =========================

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Personal Expense Tracker v1.0");
        System.out.println("  Java + SQL (SQLite) Application");
        System.out.println("========================================\n");

        // Step 1: Connect to database
        connectDatabase();

        // Step 2: Create table if not exists
        createTable();

        // Step 3: Menu-driven loop
        boolean running = true;
        while (running) {
            showMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addExpense();
                case "2" -> viewAllExpenses();
                case "3" -> viewByCategory();
                case "4" -> viewSpendingSummary();
                case "5" -> viewMonthlyReport();
                case "6" -> updateExpense();
                case "7" -> deleteExpense();
                case "8" -> {
                    running = false;
                    System.out.println("\nThank you for using Personal Expense Tracker!");
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("[ERROR] Invalid option. Please choose 1-8.");
            }
        }

        // Step 4: Close database connection
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[INFO] Database connection closed.");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to close connection: " + e.getMessage());
        }

        scanner.close();
    }
}
