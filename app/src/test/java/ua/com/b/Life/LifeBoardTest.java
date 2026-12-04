package ua.com.b.Life;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Test;

public class LifeBoardTest {

    private static LifeBoard board(int[][] cells) {
        LifeBoard b = new LifeBoard();
        for (int[] c : cells) b.toggle(c[0], c[1]);
        return b;
    }

    private static long[] keys(int[][] cells) {
        long[] k = new long[cells.length];
        for (int i = 0; i < cells.length; i++) k[i] = LifeBoard.key(cells[i][0], cells[i][1]);
        Arrays.sort(k);
        return k;
    }

    private static long[] sorted(long[] a) {
        long[] copy = a.clone();
        Arrays.sort(copy);
        return copy;
    }

    @Test
    public void keyRoundTripsNegativeCoordinates() {
        long k = LifeBoard.key(-5, -7);
        assertEquals(-5, LifeBoard.keyX(k));
        assertEquals(-7, LifeBoard.keyY(k));
    }

    @Test
    public void toggleAddsAndRemoves() {
        LifeBoard b = new LifeBoard();
        b.toggle(1, 2);
        assertTrue(b.isAlive(1, 2));
        b.toggle(1, 2);
        assertFalse(b.isAlive(1, 2));
        assertEquals(0, b.size());
    }

    @Test
    public void blockIsStable() {
        int[][] block = {{0, 0}, {1, 0}, {0, 1}, {1, 1}};
        LifeBoard b = board(block);
        LifeBoard.Generation g = b.step();
        assertEquals(0, g.births.length);
        assertEquals(0, g.deaths.length);
        assertArrayEquals(keys(block), sorted(b.snapshot()));
    }

    @Test
    public void blinkerOscillates() {
        int[][] horizontal = {{0, 1}, {1, 1}, {2, 1}};
        int[][] vertical = {{1, 0}, {1, 1}, {1, 2}};
        LifeBoard b = board(horizontal);

        LifeBoard.Generation g = b.step();
        assertArrayEquals(keys(vertical), sorted(b.snapshot()));
        assertArrayEquals(keys(new int[][]{{1, 0}, {1, 2}}), sorted(g.births));
        assertArrayEquals(keys(new int[][]{{0, 1}, {2, 1}}), sorted(g.deaths));
        assertArrayEquals(keys(horizontal), sorted(g.before));

        b.step();
        assertArrayEquals(keys(horizontal), sorted(b.snapshot()));
    }

    @Test
    public void gliderMovesDiagonallyEveryFourGenerations() {
        int[][] glider = {{1, 0}, {2, 1}, {0, 2}, {1, 2}, {2, 2}};
        int[][] moved = {{2, 1}, {3, 2}, {1, 3}, {2, 3}, {3, 3}};
        LifeBoard b = board(glider);
        for (int i = 0; i < 4; i++) b.step();
        assertArrayEquals(keys(moved), sorted(b.snapshot()));
    }

    @Test
    public void loneCellDies() {
        LifeBoard b = board(new int[][]{{3, 3}});
        LifeBoard.Generation g = b.step();
        assertEquals(1, g.deaths.length);
        assertEquals(0, b.size());
    }

    @Test
    public void clearEmptiesBoard() {
        LifeBoard b = board(new int[][]{{0, 0}, {1, 1}});
        b.clear();
        assertEquals(0, b.size());
    }

    @Test
    public void versionChangesOnEveryModification() {
        LifeBoard b = new LifeBoard();
        long v0 = b.version();
        b.toggle(0, 0);
        long v1 = b.version();
        LifeBoard.Generation g = b.step();
        long v2 = b.version();
        b.clear();
        long v3 = b.version();
        assertTrue(v0 < v1 && v1 < v2 && v2 < v3);
        assertEquals(v2, g.version);
    }

    @Test
    public void currentHasNoBirthsOrDeaths() {
        LifeBoard b = board(new int[][]{{0, 1}, {1, 1}, {2, 1}});
        LifeBoard.Generation g = b.current();
        assertEquals(3, g.before.length);
        assertEquals(0, g.births.length);
        assertEquals(0, g.deaths.length);
        assertEquals(b.version(), g.version);
    }

    @Test
    public void concurrentTogglesAndStepsDoNotThrow() throws Exception {
        LifeBoard b = new LifeBoard();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread stepper = new Thread(() -> {
            try {
                for (int i = 0; i < 2000; i++) b.step();
            } catch (Throwable t) {
                failure.set(t);
            }
        });
        stepper.start();
        for (int i = 0; i < 20000; i++) b.toggle(i % 40, (i / 40) % 40);
        stepper.join();
        if (failure.get() != null) throw new AssertionError(failure.get());
    }
}
