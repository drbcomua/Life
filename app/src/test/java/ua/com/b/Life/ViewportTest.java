package ua.com.b.Life;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ViewportTest {

    @Test
    public void mapsScreenToCells() {
        Viewport v = new Viewport(10, 0, 0);
        assertEquals(0, v.cellX(0));
        assertEquals(0, v.cellX(9.9f));
        assertEquals(1, v.cellX(10));
        assertEquals(-1, v.cellX(-0.1f));
    }

    @Test
    public void panShiftsCells() {
        Viewport v = new Viewport(10, 0, 0).panBy(25, -15);
        assertEquals(-3, v.cellX(0));
        assertEquals(1, v.cellY(0));
    }

    @Test
    public void zoomKeepsFocusPointFixed() {
        Viewport v = new Viewport(10, 5, 7);
        float focusX = 123, focusY = 45;
        float boardX = (focusX - v.originX) / v.cellSize;
        float boardY = (focusY - v.originY) / v.cellSize;

        Viewport z = v.zoomTo(25, focusX, focusY);

        assertEquals(25, z.cellSize, 0f);
        assertEquals(boardX, (focusX - z.originX) / z.cellSize, 1e-4f);
        assertEquals(boardY, (focusY - z.originY) / z.cellSize, 1e-4f);
    }
}
