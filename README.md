# Personal Expense Tracker

A desktop application for managing personal daily expenses, built with JavaFX and SQLite.

## Features

- **Add Expenses**: Record expenses with category, amount, date, and notes.
- **Expense List**: View and delete recorded expenses.
- **Analytics**: Visualize spending with Pie Charts (Categories), Bar Charts (Weekly), and Line Charts (Daily Trends).
- **Budgeting**: Set a monthly budget and get alerts when you exceed it.
- **Offline**: All data is stored locally in a SQLite database.

## Tech Stack

- **Language**: Java 17
- **UI Framework**: JavaFX
- **Database**: SQLite
- **Build Tool**: Maven
- **Charting**: JFreeChart

## How to Run

1.  **Prerequisites**: Ensure you have Java 17 (or higher) and Maven installed.
2.  **Clone the repository**:
    ```bash
    git clone https://github.com/yourusername/JavaFXExpenses.git
    ```
3.  **Build and Run**:
    ```bash
    mvn clean javafx:run
    ```
    Or open the project in **IntelliJ IDEA** and run `src/main/java/Main.java`.

## Project Structure

```
src/
  main/
    java/
      dao/          # Data Access Objects (Database interactions)
      db/           # Database connection (Singleton)
      model/        # Data models (Expense)
      service/      # Business logic (Analytics)
      ui/           # JavaFX Controllers
      Main.java     # Application entry point
    resources/
      *.fxml        # JavaFX Layouts
database/           # SQLite database file location
```
