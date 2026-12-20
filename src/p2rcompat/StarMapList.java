package p2rcompat;

/**
 * Which rows of the planet list are on the screen in AsmodeusCore's star map. The list is cut to the rows that fit (8 in
 * the map's small mode) and scrolled with the wheel. The selected planet keeps its place, its moons fill the rows below
 * it; scrolling on brings up the rest of them.
 */
public final class StarMapList {

    /** The list belongs to this planet or star system; another one starts from its top. */
    private Object owner;
    private Object selected;
    /** Rows before the first one shown, and how far it may go. */
    private int first, maxFirst;
    /** How many planets are shown, and how many moons of the selected one between them. */
    private int count, moons;

    /**
     * @param total    planets (or moons, for a zoomed planet) in the whole list
     * @param index    place of the selected one, -1 if it is not in the list
     * @param allMoons moons of the selected one
     * @param rows     rows that fit on the screen
     * @param limit    rows the list itself may take, not counting the moons
     */
    public void update(Object owner, Object selected, int total, int index, int allMoons, int rows, int limit) {
        rows = Math.max(rows, 2);
        limit = Math.max(1, Math.min(limit, rows));
        if (owner != this.owner) {
            first = 0;
        }
        if (index >= 0 && (selected != this.selected || owner != this.owner)) {
            // selected on the map, not in the list: show it
            first = Math.max(Math.min(first, index), index - limit + 1);
        }
        this.owner = owner;
        this.selected = selected;

        maxFirst = Math.max(0, total - limit);
        if (index >= 0 && allMoons > 0) {
            maxFirst = Math.max(maxFirst, Math.min(index, total + allMoons - rows));
        }
        first = Math.max(0, Math.min(first, maxFirst));

        int row = index - first;
        if (index >= 0 && row >= 0 && row < limit) {
            int below = rows - row - 1;
            moons = Math.min(allMoons, below);
            count = row + 1 + Math.min(total - index - 1, Math.min(limit - row - 1, below - moons));
        } else {
            moons = 0;
            count = Math.min(limit, total - first);
        }
    }

    /** @return false if there is nothing to scroll */
    public boolean scroll(int rows) {
        first = Math.max(0, Math.min(first + rows, maxFirst));
        return maxFirst > 0;
    }

    public int first() {
        return first;
    }

    public int count() {
        return count;
    }

    public int moons() {
        return moons;
    }

    public boolean scrollable() {
        return maxFirst > 0;
    }

    public boolean moreBelow() {
        return first < maxFirst;
    }

    public boolean belongsTo(Object body) {
        return body == owner;
    }

    public boolean isSelected(Object body) {
        return body == selected;
    }
}
