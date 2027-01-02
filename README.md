# CSC508 Group Project – Campus Print Shop Manager

A GUI-based Java Swing application developed for **CSC508 (Data Structures)** at Universiti Teknologi MARA (UiTM).

## Problem Overview

Campus print shops handle dozens of student printing requests daily, especially during assignment and exam weeks. Managing requests manually often leads to unfair print ordering, lost job records, difficulty locating specific files or students, and manual cost calculation errors.

**Campus Print Shop Manager** helps print shop staff manage incoming student print jobs in First-In, First-Out (FIFO) order, track completed and undone jobs in a Last-In, First-Out (LIFO) history log, sort and search queued jobs efficiently, calculate printing fees automatically, and persist all data across restarts using a text file.

## Features

* **Compulsory features:**
  * Add, view, edit/update, and delete print job records with input validation
  * Search queued print jobs (Sequential Search)
  * Sort queued print jobs (Merge Sort)
  * Persistent text-file storage (`data/records.txt`) with automatic save/load and safe handling of missing or empty files
* **Additional group features (4 members):**
  1. **FIFO Print Queue Processing (`Print Next`):** Processes the front job from the custom linked queue and moves it into completed history.
  2. **LIFO History & Two-Step Undo / Re-queue Stack:** Tracks completed jobs on a custom linked stack, allowing staff to mark the latest job as `Undone` and re-queue it back into the print queue.
  3. **Multi-Criteria Search & Stable Multi-Criteria Sorting:** Supports searching by Job ID (exact), File Name (partial), and Student Name (partial), plus stable sorting by Page Count or Student Name.
  4. **Print Cost Calculator & Live Shop Summary:** Automatically calculates per-job print cost (`RM 0.10 / page`) and displays live totals for queued jobs, queued pages, estimated queue cost, completed jobs, and completed revenue.

## Data Structures & Algorithms Used

* **Data Structure 1 (`src/ds/JobQueue.java` + `src/ds/Node.java`):** Custom Linked Queue (FIFO) – Stores waiting print jobs so students are served fairly in arrival order.
* **Data Structure 2 (`src/ds/HistoryStack.java` + `src/ds/Node.java`):** Custom Linked Stack (LIFO) – Stores completed/undone print jobs so the most recent job can be undone or re-queued immediately.
* **Sorting Algorithm (`src/algo/RecordSorter.java`):** Merge Sort (`O(n log n)`) – Sorts queued jobs by page count or student name while preserving FIFO arrival order on ties (stable sort).
* **Searching Algorithm (`src/algo/RecordSearcher.java`):** Sequential Search (`O(n)`) – Searches queued jobs by exact Job ID or partial, case-insensitive File Name and Student Name.

## Project Structure

```text
CSC508-Project/
├── data/
│   └── records.txt          # Sample persistent text-file records (QUEUE & HISTORY)
├── src/
│   ├── Main.java            # Application entry point
│   ├── algo/
│   │   ├── RecordSearcher.java
│   │   └── RecordSorter.java
│   ├── ds/
│   │   ├── HistoryStack.java
│   │   ├── JobQueue.java
│   │   └── Node.java
│   ├── gui/
│   │   └── MainWindow.java
│   ├── io/
│   │   └── FileManager.java
│   └── model/
│       └── PrintJob.java
└── README.md
```

## How to Compile and Run

Make sure **Java (JDK 8 or newer)** is installed on your computer.

### Option 1: Using an IDE (VS Code / NetBeans / IntelliJ)

1. Open the `CSC508-Project` folder in your IDE.
2. Open `src/Main.java`.
3. Click **Run**.

### Option 2: Using the Terminal

1. Open a terminal inside the `CSC508-Project` folder.
2. Compile the code:

   ```bash
   javac -d out src/model/*.java src/ds/*.java src/algo/*.java src/io/*.java src/gui/*.java src/Main.java
   ```

3. Run the app:

   ```bash
   java -cp out Main
   ```

## Group Members & Contributions

| Name | Student ID | Main Contribution |
| :--- | :--- | :--- |
| AHMAD DANISH AZHARIN BIN AHMAD JOSLI | 2026132067 | Custom `Node.java` & `JobQueue.java` (FIFO Queue), `RecordSorter.java` (Merge Sort), data structure integration |
| MUHAMMAD DANISH BIN SAMSONG BAHARIN | 2026117227 | Project setup & `README.md`, `HistoryStack.java` (LIFO Stack), `RecordSearcher.java` (Sequential Search) |
| MUHAMAD FAIEZ HAKIM BIN MOHD ZULKELI | 2026138823 | `MainWindow.java` (Java Swing GUI, input validation, CRUD/sort/search controls, summary display) |
| ANAS FARIHIN BIN JAZLAN | 2026112541 | `PrintJob.java` (data model & cost logic), `FileManager.java` (text-file persistence), `Main.java`, sample `records.txt` |
