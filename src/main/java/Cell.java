public class Cell {

    private Unit occupant;

    /**
     * Creates empty board cell
     */
    public Cell() {
        occupant = null;
    }

    /**
     * Returns unit currently occupying this cell
     *
     * @return occupying unit or null if cell is empty
     */
    public Unit getOccupant() {
        return occupant;
    }

    /**
     * Places unit in this cell
     *
     * @param unit unit to place
     * @throws IllegalArgumentException if the unit is null
     * @throws IllegalStateException if the cell is already occupied
     */
    public void placeUnit(Unit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Unit cannot be null.");
        }

        if (!isEmpty()) {
            throw new IllegalStateException("Cell is already occupied.");
        }

        occupant = unit;
    }

    /**
     * Removes + returns unit occupying this cell
     *
     * @return the removed unit or null if cell was empty
     */
    public Unit removeUnit() {
        Unit removedUnit = occupant;
        occupant = null;
        return removedUnit;
    }

    /**
     * Returns whether this cell currently contains no unit
     */
    public boolean isEmpty() {
        return occupant == null;
    }
}