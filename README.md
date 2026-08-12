# Student Management System

[![CI](https://github.com/shivakumargowni042/CODSOFT-TASKNO-1/actions/workflows/ci.yml/badge.svg)](https://github.com/shivakumargowni042/CODSOFT-TASKNO-1/actions/workflows/ci.yml)

A command-line application built in Java for managing student records. It handles the full CRUD cycle — adding, viewing, searching, updating, and deleting records — and persists everything to a plain-text data file so nothing is lost between runs. The project was built as part of the CodSoft Industrial Training Programme (Week 1).

## Overview

Rather than using a database, this project keeps the entire dataset in memory inside an `ArrayList` and writes it to a local `students.txt` file on every change. On startup the file is read back and the records are restored. This keeps the whole thing dependency-free: compile, run, and go.

The interface is a numbered menu loop. Every screen draws a centered banner with color-coded output (terminal supported), and tables use fixed-width columns with visible borders so the layout stays aligned regardless of the terminal.

## Features

| Option | What it does |
| --- | --- |
| 1. Add Student | Validates ID uniqueness, age range (5–150), marks range (0–100), and email format before saving |
| 2. View All Students | Lists records sorted by ID in a bordered table, plus a pass/fail summary |
| 3. Search Student | Search by exact ID *or* case-insensitive name/course keyword |
| 4. Update Student | Edits any field; leaving a field blank keeps its current value |
| 5. Delete Student | Shows the record first and asks for confirmation before removing it |
| 6. Student Statistics | Overall averages, highest/lowest marks, pass rate, grade distribution, gender breakdown, and per-course stats |
| 7. Sort Students | Re-sorts the listing by ID, name, age, or marks |
| 8. Export to CSV | Exports every record to `students.csv` (opens directly in Excel/Sheets) |
| 9. Delete All Records | Clears the whole dataset after a confirmation prompt |
| 0. Exit | Shuts the application down |

### Extras worth noting

- **Grade letters** are derived automatically from marks: A (90+), B (80+), C (70+), D (40+), F (below 40). A student is considered *Passed* at 40 or above.
- **Input hardening:** empty required fields, out-of-range numbers, malformed emails, and the reserved `|` delimiter character are all rejected at the prompt.
- **Persistence:** every mutation writes straight through to `students.txt`; a corrupted or missing file simply starts the app with an empty list rather than crashing it.
- **CSV escaping:** fields containing commas or quotes are properly quoted so names like `Smith, John` survive the export intact.

## Requirements

- Java JDK **17 or newer** (the code uses `String.repeat`, text blocks aren't required, so any SE 17+ build works)
- A terminal that supports ANSI colour codes (Windows Terminal, modern cmd/PowerShell, VS Code integrated terminal, any Linux/macOS terminal)

## Getting Started

```bash
# 1. Compile everything in the src folder
javac *.java

# 2. Run the application
java Main
```

That is all there is to it. No build tool, no external libraries.

## Project Structure

```
StudentManagementSystem/
|-- src/
|   |-- Main.java            # Entry point; prints the menu and routes user choices
|   |-- Console.java         # UI helpers: ANSI colours, banners, screen clearing, pauses
|   |-- Student.java         # Model class; one instance holds one student record
|   |-- StudentManager.java  # All business logic and file persistence
|   |-- students.txt         # Auto-generated data file (created on first save)
|   |-- students.csv         # Generated when you use the Export option
|-- README.md
|-- Screenshots/
    |-- 01-main-menu.png
    |-- 02-add-student-prompt.png
    |-- ...
```

## Menu Map

```
========================================
          STUDENT MANAGEMENT SYSTEM
========================================
  1. Add Student
  2. View All Students
  3. Search Student
  4. Update Student
  5. Delete Student
  6. Student Statistics
  7. Sort Students
  8. Export to CSV
  9. Delete All Records
  0. Exit

Enter Choice:
```

## Sample Output

The listing below is what "View All Students" produces when two records already exist:

```
========================================
              ALL STUDENTS
========================================
+-------+-----------------+-----------------+----------+-------+--------+
| ID    | NAME            | COURSE          | MARKS    | GRADE | STATUS |
+-------+-----------------+-----------------+----------+-------+--------+
| 102   | Bob Smith       | Physics         | 70.00    | C     | PASS   |
| 103   | Carol Lee       | Physics         | 45.00    | D     | PASS   |
+-------+-----------------+-----------------+----------+-------+--------+
Total: 2 student(s) | Passed: 2 | Failed: 0
```

In a colour-capable terminal the banners render in blue/cyan, success messages in green, warnings in yellow, and errors in red, which makes reading output while navigating menus much easier.

## Screenshots

The `Screenshots/` folder contains a run-through of the full workflow, in order:

1. `01-main-menu.png` — the main menu
2. `02-add-student-prompt.png` — capturing a new student's details
3. `03-student-1-added.png` — first record confirmed
4. `04-student-2-added.png` — second record confirmed
5. `05-view-all.png` — the full list
6. `06-search.png` — searching by ID
7. `07-update.png` — editing a record
8. `08-average-marks.png` — the statistics screen
9. `09-delete.png` — the delete confirmation flow
10. `10-final-list.png` — the list after deletion
11. `11-exit.png` — clean exit

## Data File Format

Records are stored one per line, field-separated with `|`:

```
102|Bob Smith|99|Male|Physics|b@b.com|555|70.0
```

Field order: `id | name | age | gender | course | email | phone | marks`. The loader expects exactly eight fields per line and silently skips anything malformed — including lines with errant numbers, out-of-range ages or marks, invalid IDs, and duplicate IDs — so a hand-edited or truncated file won't take the application down.

## Design Notes

- **Why `ArrayList`?** The dataset here is small and every operation either touches one record by ID or walks the whole list, so an ordered, resizable list is the simplest fit. Indexed random access also keeps the sort/statistics passes straightforward.
- **Where validation lives:** raw parsing (`readInt`, `readDoubleInRange`) sits in `StudentManager` next to the business rules (age and marks bounds, pass mark), while `Student` is deliberately a dumb data holder with only computed conveniences like `getGrade()`.
- **Separation of concerns:** `Main` only drives the menu; `StudentManager` owns data and persistence; `Console` owns all terminal rendering. Adding a menu entry is a two-line change.

## Roadmap

Ideas that didn't make this week's cut:

- Move persistence from a delimited text file to JSON or an embedded database (SQLite) for stronger integrity.
- Add subject-wise marks for each student instead of a single overall mark.
- Command-line arguments to run non-interactively (e.g. a batch import flag).
- A CSV *import* to complement the current export.

## License

This project is released for educational use as part of the CodSoft Industrial Training & Internship Certificate Programme.