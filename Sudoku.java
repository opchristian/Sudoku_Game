/**
 *  Name: Christian Opoku
 * Course: CS231
 * Professor: Professor Isaac Lage
 * Date: April 08,2026
 * 
 * Sudoku solver class.
 * 
 * This class stores a Board, an optional LandscapeDisplay for visualization,
 * and a delay value that controls the speed of the visualization.
 * 
 * It solves Sudoku puzzles using stack-based depth-first search with backtracking.
 */

import java.util.Stack;
public class Sudoku {

    // The Sudoku board being solved
    private Board board;

    // Visualization speed in milliseconds
    private int delay;

    // Optional display for showing the board while solving
    private LandscapeDisplay ld;

    /**
     * Creates a Sudoku object using a randomly generated board.
     * 
     * @param numLocked number of initially locked values
     * @param delay delay in milliseconds for visualization
     */
    public Sudoku(int numLocked, int delay) {
        this.board = new Board(numLocked);
        this.delay = delay;

        // Only show the visualization if delay is greater than 0
        if (delay > 0) {
            this.ld = new LandscapeDisplay(board);
        } else {
            this.ld = null;
        }
    }

    /**
     * Creates a Sudoku object from a file.
     * 
     * @param filename name of the board file
     * @param delay delay in milliseconds for visualization
     */
    public Sudoku(String filename, int delay) {
        this.board = new Board(filename);
        this.delay = delay;

        // Only show the visualization if delay is greater than 0
        if (delay > 0) {
            this.ld = new LandscapeDisplay(board);
        } else {
            this.ld = null;
        }
    }

    /**
     * Finds the next valid value for a given cell.
     * 
     * We start searching at the cell's current value + 1, so that when we
     * backtrack we only try values we have not already tried.
     * 
     * @param cell the cell to update
     * @return the next valid value for this cell, or 0 if none exists
     */
    public int findNextValue(Cell cell) {
        int row = cell.getRow();
        int col = cell.getCol();

        // Start at current value + 1 so we only try new values
        for (int val = cell.getValue() + 1; val <= 9; val++) {
            if (board.validValue(row, col, val)) {
                return val;
            }
        }

        // Return 0 if no valid remaining value exists
        return 0;
    }

    /**
     * Finds the next cell to work on using the default strategy from the lab:
     * scan row by row, column by column until finding an empty cell.
     * 
     * When an empty cell is found, try to assign it the next valid value.
     * If a valid value exists, set the cell to that value and return the cell.
     * If no valid value exists, return null to indicate that we must backtrack.
     * 
     * @return the next cell that was updated, or null if no valid move exists
     */
    public Cell findNextCell() {

        // Scan the board row by row, column by column
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {

                // Look for an empty cell
                if (board.value(r, c) == 0) {

                    // Get the cell object
                    Cell cell = board.get(r, c);

                    // Find the next valid value for this cell
                    int nextValue = findNextValue(cell);

                    // If a valid value exists, place it and return the cell
                    if (nextValue != 0) {
                        board.set(r, c, nextValue);
                        return cell;
                    }

                    // If no valid value exists for the first empty cell we found,
                    // then this path cannot continue and we must backtrack
                    return null;
                }
            }
        }

        // If no empty cells remain, the board is fully assigned
        return null;
    }

    /**
     * Counts how many cells are currently unspecified (equal to 0).
     * 
     * This is used to know how many cells must be filled to complete the board.
     * 
     * @return number of cells whose value is 0
     */
    private int countUnspecifiedCells() {
        int count = 0;

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                if (board.value(r, c) == 0) {
                    count++;
                }
            }
        }

        return count;
    }

    /**
     * Solves the Sudoku puzzle using a stack and backtracking.
     * 
     * Algorithm:
     * 1. Allocate an empty stack.
     * 2. While the stack size is less than the number of unspecified cells:
     *    - call findNextCell()
     *    - while next is null and stack is non-empty:
     *         pop a cell
     *         find its next possible value
     *         set the cell to that value
     *         if the cell's value is not 0, next becomes this cell
     *    - if next is still null, there is no solution
     *    - otherwise push next onto the stack
     * 3. If we fill all unspecified cells, return true
     * 
     * @return true if solved, false otherwise
     */
    public boolean solve() {

        // Stack used to remember the cells we have assigned so we can backtrack
        Stack<Cell> stack = new Stack<>();

        // Count how many cells must be filled
        int unspecified = countUnspecifiedCells();

        // Continue until we have successfully assigned all unspecified cells
        while (stack.size() < unspecified) {

            // Slow down the visualization if requested
            if (delay > 0 && ld != null) {
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                ld.repaint();
            }

            // Try to move forward by finding and assigning the next cell
            Cell next = findNextCell();

            // If we got stuck, backtrack while possible
            while (next == null && !stack.isEmpty()) {

                // Pop the most recently assigned cell
                Cell cell = stack.pop();

                // Try the next value for that cell
                int nextValue = findNextValue(cell);

                // Update the board with that next value
                board.set(cell.getRow(), cell.getCol(), nextValue);

                // If this cell now has a nonzero value, we can continue from here
                if (board.value(cell.getRow(), cell.getCol()) != 0) {
                    next = cell;
                }
            }

            // If next is still null, then no solution exists
            if (next == null) {
                board.finished = true;

                if (ld != null) {
                    ld.repaint();
                }

                return false;
            }

            // Otherwise, remember this successful assignment
            stack.push(next);
        }

        // Mark the board as finished
        board.finished = true;

        // Final repaint so the solved board shows up
        if (ld != null) {
            ld.repaint();
        }

        return true;
    }

    /**
     * Returns the board as a string.
     * 
     * @return string representation of the board
     */
    public String toString() {
        return board.toString();
    }

    /**
     * Main method for testing.
     * 
     * You can use either:
     *   new Sudoku(0, 0)          for a blank/random board with no visualization
     *   new Sudoku("board1.txt", 0) for a board file solved quickly
     *   new Sudoku("board1.txt", 10) for a board file with visualization
     */
    public static void main(String[] args) {
        // OPTION 1: Solve a board from a file quickly in the terminal
        // Sudoku s = new Sudoku("board1.txt", 0);

        // OPTION 2: Solve a board from a file with visualization
        Sudoku s = new Sudoku("board1.txt", 10);

        
        // OPTION 3: Solve a randomly generated board with 0 locked values
        // Sudoku s = new Sudoku("board1.txt", 50);

        // Print the initial board
        System.out.println("Initial Board:");
        System.out.println(s);

        // Solve the board
        boolean solved = s.solve();

        // Print whether a solution was found
        System.out.println("Solved: " + solved);

        // Print the final board
        System.out.println("Final Board:");
        System.out.println(s);

        // If delay was 0, create a display after solving so you can screenshot it
        if (s.delay == 0) {
            s.ld = new LandscapeDisplay(s.board);
            s.ld.repaint();

            // Keep the solved board on the screen for a while for screenshots
            try {
                Thread.sleep(15000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}