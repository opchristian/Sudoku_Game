# CS231 Sudoku Solver / Sudoku Board System

## Overview

**Sudoku** is a logic puzzle played on a 9×9 grid. The goal is to fill every cell with digits **1–9** so that each row, each column, and each of the nine 3×3 blocks contains every digit exactly once. Clues are given as prefilled cells; empty cells must be deduced (or searched) while respecting those rules.

This project is a **Java implementation** of a Sudoku **board model**, **move validation**, **optional visualization**, and a **solver** that completes valid puzzles using **depth-first search with backtracking** (implemented with an explicit stack).

---

## How the Board Works

| Concept | Description |
|--------|-------------|
| **Grid size** | The board is a fixed **9×9** grid. |
| **Cells** | Each square is a `Cell` that stores its **row**, **column**, **value**, and whether it is **locked** (a given clue that must not change). |
| **Empty cells** | A value of **0** represents an **empty** (unsolved) cell. |
| **Validity** | Before placing a digit, the program checks **Sudoku rules**: no duplicate in the same **row**, **column**, or **3×3 block**. |
| **Solving** | The solver assigns values to empty cells, and when it reaches a dead end it **backtracks**, trying the next valid value until a full solution is found (or none exists). |

---

## Main Java Files

| File | Role |
|------|------|
| **`Cell.java`** | Represents **one square** on the board: position, numeric value, and locked state. |
| **`Board.java`** | Holds the full grid as a **2D array of `Cell` objects**, loads puzzles from **text files** (`board1.txt`, `board2.txt`), validates placements, checks solutions, and supports drawing support for the display. |
| **`Sudoku.java`** | **Entry point** for running the solver: owns a `Board`, runs **`solve()`** using **stack-based DFS with backtracking**, optionally drives **`LandscapeDisplay`** when a non-zero delay is set. |
| **`SudokuTests.java`** | **Automated checks** for the solver (e.g., blank board, sparse random boards); prints a simple **score / total** summary. |
| **`LandscapeDisplay.java`** | **Graphical display** of the board during solving when visualization is enabled (`delay > 0`). |

---

## System Design

```mermaid
flowchart TB
    subgraph Entry["Entry & verification"]
        Main["Sudoku.main"]
        Tests["SudokuTests.main"]
    end

    subgraph Core["Core Sudoku Logic"]
        SudokuClass["Sudoku"]
        Board["Board"]
        Cell["Cell"]
    end

    subgraph UI["Visualization"]
        LD["LandscapeDisplay"]
    end

    subgraph Data["Puzzle input"]
        Files["board1.txt / board2.txt"]
    end

    Main --> SudokuClass
    Tests --> SudokuClass

    SudokuClass --> Board
    SudokuClass --> LD
    Board --> Cell
    LD --> Board

    Board --> Files

    SudokuClass -->|"Solver: stack-based DFS + backtracking"| Board
    Board -->|"validValue(), set(), value()"| Cell
```

The program starts from `Sudoku.main` or `SudokuTests.main`. `Sudoku` coordinates the solving process, `Board` manages the 9x9 grid and checks whether moves are valid, and `Cell` represents each individual square. Puzzle files such as `board1.txt` and `board2.txt` provide the starting board. If visualization is enabled, `LandscapeDisplay` renders the board while the solver runs.

---

## How to Run

From the project directory (same folder as the `.java` files and sample boards):

```bash
javac *.java
java Sudoku
```

Run the included tests:

```bash
java SudokuTests
```

**Note:** `Sudoku.java` is configured to load a puzzle file (for example `board1.txt`) and may open a **visual window** when a positive visualization delay is set. Ensure board files are in the working directory when you run the program.

---

## What I Learned

- **Object-oriented programming** — Separating **`Cell`** (one square) from **`Board`** (the grid) and **`Sudoku`** (solver / orchestration) made the design easier to reason about and extend.
- **2D arrays and grid logic** — Representing the board as `Cell[][]`, indexing by row/column, and mapping cells to **3×3 blocks** reinforced structured iteration over a grid.
- **Search and backtracking** — The solver explores candidate assignments and **undoes** choices when they lead to contradictions; using an explicit **stack** mirrors recursive backtracking while staying under full manual control.
- **Testing Java classes** — A small **`SudokuTests`** harness validates behaviors (including harder random cases) and gives fast feedback during development.
- **Separation of concerns** — Puzzle I/O and validation live on **`Board`**; solving strategy lives on **`Sudoku`**; display is isolated in **`LandscapeDisplay`**, so logic and UI do not tangle.

---

## Future Improvements

- **Richer GUI** — Polish the visualization (themes, cell highlighting for conflicts, step controls).
- **Better puzzle input** — Paste-a-puzzle UI, PGN-style or CSV import, and clearer error messages for invalid files.
- **Difficulty levels** — Rate puzzles by clue count or human-style solving metrics.
- **Timer or scoring** — Time-to-solve, hint penalties, or streak tracking for practice mode.
- **Solver explanation mode** — Step-by-step narrative of placements and backtrack events for learning.

---

## Repository Structure

```
CS231_Project5/
├── README.md
├── .gitignore
├── Cell.java              # One cell on the board
├── Board.java             # 9×9 grid, validation, file loading
├── Sudoku.java            # Solver + main entry point
├── SudokuTests.java       # Automated tests / score output
├── LandscapeDisplay.java  # Optional graphical board
├── board1.txt             # Sample puzzle file
└── board2.txt             # Sample puzzle file
```

---

*Course project — CS231. Implements a complete Sudoku board representation and a backtracking solver in Java.*
