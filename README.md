> **Nhóm OOP:** đọc [hướng dẫn chạy](README_TEAM.md), [quy tắc Git](CONTRIBUTING.md) và [kế hoạch 3 tuần](docs/ROADMAP.md). Phần dưới là README gốc.

# Finance Tracker

A personal finance manager built with JavaFX to track expenses, manage categories, set savings goals, and view financial reports.

## Features

- Add expense entries with date, category, amount, and notes
- Set and track monthly savings goals
- View transaction history in a table
- Generate financial reports with pie charts
- Manage custom expense categories
- Spending alerts when you exceed your goals
- Input validation and error handling

## Requirements

- Java 21 or higher
- JavaFX SDK 21+ (download from https://openjfx.io/)

## Setup

1. Install Java 21 from https://adoptium.net/
2. Download JavaFX SDK 21 from https://openjfx.io/ and extract it somewhere (e.g., `C:\javafx-sdk-21`)
3. Compile the code:
   ```
   cd src
   javac -cp "..\lib\*" *.java
   ```
4. Run the application:
   ```
   java --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls,javafx.fxml -cp "..\lib\*;." MainMenuWindow
   ```

Or use the batch file (edit it first to set your JavaFX path):
```
.\run_with_javafx.bat "C:\javafx-sdk-21\lib"
```

## How It Works

Transactions are saved to `spendings.csv`, goals to `savingsGoal.txt`, and categories to `categories.txt`. Reports are exported to the `reports/` folder.

## Project Structure

```
src/                    - Source code
lib/                    - JavaFX libraries
categories.txt          - Default categories
```

## License

MIT License
