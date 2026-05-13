/**
 *  Name: Christian Opoku
 * Course: CS231
 * Professor: Professor Isaac Lage
 * Date: April 08,2026
 *
 * Purpose:
 * This class represents a single cell in a Sudoku board.
 * Each cell stores its position (row, col), its value,
 * and whether the value is locked (fixed) or editable.
 */

import java.awt.Color;     // for setting drawing colors
import java.awt.Graphics;  // for drawing on screen

public class Cell {

    private int row;       // row position of the cell
    private int col;       // column position of the cell
    private int value;     // value stored in the cell (0–9)
    private boolean locked; // whether the value is fixed

    /**
     * Constructor: creates an unlocked cell
     */
    public Cell(int row, int col, int value) {
        this.row = row;        // set row
        this.col = col;        // set column
        this.value = value;    // set value
        this.locked = false;   // default: not locked
    }

    /**
     * Constructor: creates a cell with locked status
     */
    public Cell(int row, int col, int value, boolean locked) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.locked = locked;
    }

    /**
     * Returns row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns cell value
     */
    public int getValue() {
        return value;
    }

    /**
     * Sets a new value for the cell
     */
    public void setValue(int newval) {
        this.value = newval;
    }

    /**
     * Returns true if cell is locked
     */
    public boolean isLocked() {
        return locked;
    }

    /**
     * Sets locked status
     */
    public void setLocked(boolean lock) {
        this.locked = lock;
    }

    /**
     * Converts value to string (for printing)
     */
    public String toString() {
        return Integer.toString(value);
    }

    /**
     * Draws the cell value on the board
     * Locked cells → BLUE
     * Editable cells → RED
     */
    public void draw(Graphics g, int x, int y, int scale) {

        // convert integer value to character (e.g., 5 → '5')
        char toDraw = (char) ('0' + value);

        // set color depending on locked status
        if (locked) {
            g.setColor(Color.BLUE);
        } else {
            g.setColor(Color.RED);
        }

        // draw the character at given position
        g.drawChars(new char[]{toDraw}, 0, 1, x, y);
    }

}