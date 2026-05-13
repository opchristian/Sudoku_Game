/*
 * Name: Christian Opoku
 * Course: CS231
 * Professor: Professor Isaac Lage
 * Date: April 08, 2026
 *
 * Purpose:
 * This class represents a 9x9 Sudoku board using a 2D array of Cell objects.
 * It supports reading a board from a file, accessing and modifying cells,
 * validating moves, checking whether a solution is correct, and drawing the board.
 */

import java.io.*;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

/**
 * Represents a 9x9 Sudoku board.
 */
public class Board {

    private static final int SIZE = 9;   // fixed board size
    private Cell[][] cells;              // 2D grid of Cell objects
    public boolean finished = false;     // flag used for visualization status

    /**
     * Default constructor.
     * Initializes an empty board where all cell values are 0.
     */
    public Board() {
        cells = new Cell[SIZE][SIZE];

        // Initialize every cell with value 0
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                cells[r][c] = new Cell(r, c, 0);
            }
        }
    }

    /**
     * Constructor that loads a board from a file.
     * 
     * @param filename the file containing the Sudoku board
     */
    public Board(String filename) {
        this();          // initialize empty board first
        read(filename);  // then fill values from file
    }

    /**
     * Constructor that generates a random board with locked values.
     * 
     * @param numLocked the number of cells to lock with valid values
     */
    public Board(int numLocked) {
        this();  // start with empty board

        Random rand = new Random();
        int count = 0;

        // Keep placing values until desired number of locked cells is reached
        while (count < numLocked) {

            int r = rand.nextInt(SIZE);
            int c = rand.nextInt(SIZE);

            // Only place values in empty cells
            if (cells[r][c].getValue() == 0) {

                int val = rand.nextInt(9) + 1;

                // Only place value if it is valid under Sudoku rules
                if (validValue(r, c, val)) {
                    cells[r][c].setValue(val);
                    cells[r][c].setLocked(true);
                    count++;
                }
            }
        }
    }

    /**
     * Returns the number of rows in the board.
     * 
     * @return number of rows (always 9)
     */
    public int getRows() {
        return SIZE;
    }

    /**
     * Returns the number of columns in the board.
     * 
     * @return number of columns (always 9)
     */
    public int getCols() {
        return SIZE;
    }

    /**
     * Returns the cell at a given position.
     * 
     * @param r row index
     * @param c column index
     * @return the Cell object at (r, c)
     */
    public Cell get(int r, int c) {
        return cells[r][c];
    }

    /**
     * Checks if a cell is locked (cannot be changed).
     * 
     * @param r row index
     * @param c column index
     * @return true if the cell is locked, false otherwise
     */
    public boolean isLocked(int r, int c) {
        return cells[r][c].isLocked();
    }

    /**
     * Counts how many cells are locked in the board.
     * 
     * @return number of locked cells
     */
    public int numLocked() {
        int count = 0;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (cells[r][c].isLocked()) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Returns the value stored at a specific cell.
     * 
     * @param r row index
     * @param c column index
     * @return the integer value at (r, c)
     */
    public int value(int r, int c) {
        return cells[r][c].getValue();
    }

    /**
     * Sets the value of a cell.
     * 
     * @param r row index
     * @param c column index
     * @param value the new value to assign
     */
    public void set(int r, int c, int value) {
        cells[r][c].setValue(value);
    }

    /**
     * Sets the value and locked status of a cell.
     * 
     * @param r row index
     * @param c column index
     * @param value value to assign
     * @param locked whether the cell should be locked
     */
    public void set(int r, int c, int value, boolean locked) {
        cells[r][c].setValue(value);
        cells[r][c].setLocked(locked);
    }

    /**
     * Reads a Sudoku board from a file.
     * Each line corresponds to a row of numbers.
     * 
     * @param filename the file to read
     * @return true if the file is read successfully, false otherwise
     */
    public boolean read(String filename) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(filename));

            String line;
            int row = 0;

            // Read file line by line
            while ((line = br.readLine()) != null && row < SIZE) {

                String[] arr = line.split("[ ]+");

                // Convert each value in the row
                for (int col = 0; col < arr.length; col++) {
                    int value = Integer.parseInt(arr[col]);

                    cells[row][col].setValue(value);

                    // Lock cells that are non-zero (original puzzle values)
                    cells[row][col].setLocked(value != 0);
                }

                row++;
            }

            br.close();
            return true;

        } catch (IOException e) {
            System.out.println("Error reading file: " + filename);
        }

        return false;
    }

    /**
     * Checks if placing a value at a specific position is valid.
     * Ensures no duplicates exist in row, column, or 3x3 subgrid.
     * 
     * @param row row index
     * @param col column index
     * @param value value to test
     * @return true if the placement is valid, false otherwise
     */
    public boolean validValue(int row, int col, int value) {

        // Value must be between 1 and 9
        if (value < 1 || value > 9) return false;

        // Check row for duplicates
        for (int c = 0; c < SIZE; c++) {
            if (c != col && cells[row][c].getValue() == value) {
                return false;
            }
        }

        // Check column for duplicates
        for (int r = 0; r < SIZE; r++) {
            if (r != row && cells[r][col].getValue() == value) {
                return false;
            }
        }

        // Check 3x3 subgrid for duplicates
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;

        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {

                // Skip checking the current cell itself
                if ((r != row || c != col) &&
                    cells[r][c].getValue() == value) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Checks if the board is a complete and valid solution.
     * 
     * @return true if all cells are filled and valid, false otherwise
     */
    public boolean validSolution() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {

                int val = cells[r][c].getValue();

                // If any cell is empty or invalid, solution is not complete
                if (val == 0) return false;
                if (!validValue(r, c, val)) return false;
            }
        }
        return true;
    }

    /**
     * Draws the Sudoku board on the screen.
     * 
     * @param g graphics object
     * @param scale scaling factor for display
     */
    public void draw(Graphics g, int scale) {

        // Draw each cell in its correct position
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                cells[r][c].draw(g, c * scale + 5, r * scale + 10, scale);
            }
        }

        // Display result message when finished
        if (finished) {
            if (validSolution()) {
                g.setColor(new Color(0, 127, 0));
                g.drawString("Hurray!", scale * 3, scale * 10);
            } else {
                g.setColor(new Color(127, 0, 0));
                g.drawString("No solution!", scale * 3, scale * 10);
            }
        }
    }

    /**
     * Returns a string representation of the board.
     * 
     * @return formatted string of board values
     */
    public String toString() {
        String result = "";

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                result += cells[r][c].getValue() + " ";
            }
            result += "\n";
        }

        return result;
    }

    /**
     * Main method for testing Board class.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Board b = new Board("board1.txt");
        System.out.println(b);
    }
}