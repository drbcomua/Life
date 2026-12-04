package ua.com.b.Life;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Unbounded Game of Life board. All methods are thread-safe: the UI thread
 * toggles and clears cells while the drawing thread advances generations.
 *
 * Cells are stored as packed (x, y) longs, see {@link #key(int, int)}.
 */
final class LifeBoard {

    /** One generation transition: the cells before the step and what changed. */
    static final class Generation {
        final long[] before;
        final long[] births;
        final long[] deaths;

        Generation(long[] before, long[] births, long[] deaths) {
            this.before = before;
            this.births = births;
            this.deaths = deaths;
        }
    }

    private final Set<Long> cells = new HashSet<>();

    static long key(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }

    static int keyX(long key) {
        return (int) (key >> 32);
    }

    static int keyY(long key) {
        return (int) key;
    }

    synchronized void toggle(int x, int y) {
        Long k = key(x, y);
        if (!cells.remove(k)) cells.add(k);
    }

    synchronized void clear() {
        cells.clear();
    }

    synchronized boolean isAlive(int x, int y) {
        return cells.contains(key(x, y));
    }

    synchronized int size() {
        return cells.size();
    }

    synchronized long[] snapshot() {
        return toArray(cells);
    }

    /** Advances the board by one generation and returns what changed. */
    synchronized Generation step() {
        long[] before = toArray(cells);

        // Count live neighbours of every cell adjacent to a live cell: O(n).
        Map<Long, Integer> neighbours = new HashMap<>(before.length * 8);
        for (long cell : before) {
            int x = keyX(cell), y = keyY(cell);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;
                    Long k = key(x + dx, y + dy);
                    Integer n = neighbours.get(k);
                    neighbours.put(k, n == null ? 1 : n + 1);
                }
            }
        }

        List<Long> births = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : neighbours.entrySet()) {
            if (e.getValue() == 3 && !cells.contains(e.getKey())) births.add(e.getKey());
        }
        List<Long> deaths = new ArrayList<>();
        for (long cell : before) {
            Integer n = neighbours.get(cell);
            if (n == null || (n != 2 && n != 3)) deaths.add(cell);
        }

        cells.removeAll(deaths);
        cells.addAll(births);
        return new Generation(before, toArray(births), toArray(deaths));
    }

    private static long[] toArray(Collection<Long> source) {
        long[] result = new long[source.size()];
        int i = 0;
        for (long k : source) result[i++] = k;
        return result;
    }
}
