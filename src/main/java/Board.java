public class Board {

    private final Cell[][] cells;

    /**
     * Creates empty square game board
     *
     * @param dimension number of rows/columns
     */
    public Board(int dimension) {
        if (dimension <= 0 || dimension > 26) {
            throw new IllegalArgumentException(
                    "Board dimension must be between 1 and 26.");
        }

        cells = new Cell[dimension][dimension];

        for (int row = 0; row < dimension; row++) {
            for (int column = 0; column < dimension; column++) {
                cells[row][column] = new Cell();
            }
        }
    }

    /**
     * Returns dimension of this square board
     */
    public int getDimension() {
        return cells.length;
    }

    /**
     * Returns cell at the specified coordinates
     *
     * @throws IndexOutOfBoundsException if the coordinates are outside
     *                                   board
     */
    public Cell getCell(int row, int column) {
        validateCoordinates(row, column);
        return cells[row][column];
    }

    /**
     * Places a unit at specified position
     */
    public void placeUnit(Unit unit, int row, int column) {
        getCell(row, column).placeUnit(unit);
    }

    /**
     * Removes + returns unit at specified position
     */
    public Unit removeUnit(int row, int column) {
        return getCell(row, column).removeUnit();
    }

    /**
     * Moves unit from one board position to another:
     *
     * Destination must be empty
     * Movement distance/direction are determined by battle logic
     * (not the board)
     */
    public void moveUnit(
            int fromRow,
            int fromColumn,
            int toRow,
            int toColumn) {

        Cell source = getCell(fromRow, fromColumn);
        Cell destination = getCell(toRow, toColumn);

        if (source.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot move a unit from an empty cell.");
        }

        if (!destination.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot move a unit into an occupied cell.");
        }

        Unit unit = source.removeUnit();
        destination.placeUnit(unit);
    }

    /**
     * Displays current state of board
     *
     * S = Samurai
     * B = Beast
     * * = Empty cell
     */
    public void displayBoard() {
        System.out.println("\nCurrent Board State:");

        // Display column numbers
        System.out.print("  ");
        for (int column = 0; column < cells.length; column++) {
            System.out.print(column + " ");
        }
        System.out.println();

        // Display each row using letter labels
        for (int row = 0; row < cells.length; row++) {
            System.out.print((char) ('A' + row) + " ");

            for (int column = 0; column < cells.length; column++) {
                Unit occupant = cells[row][column].getOccupant();

                if (occupant instanceof Samurai) {
                    System.out.print("S ");
                } else if (occupant instanceof Beast) {
                    System.out.print("B ");
                } else {
                    System.out.print("* ");
                }
            }

            System.out.println();
        }
    }

    /**
     * Converts board row letter to its 0 based array index
     *
     * Example: A to 0, B to 1, C to 2, etc.
     */
    public static int letterToRow(char letter) {
        return Character.toUpperCase(letter) - 'A';
    }

    /**
     * Ensures coordinates are within the board
     */
    private void validateCoordinates(int row, int column) {
        if (row < 0 || row >= cells.length
                || column < 0 || column >= cells.length) {

            throw new IndexOutOfBoundsException(
                    "Board coordinates are outside the valid range.");
        }
    }
}