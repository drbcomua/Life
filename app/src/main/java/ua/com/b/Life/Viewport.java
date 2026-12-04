package ua.com.b.Life;

/**
 * Immutable mapping between board cells and screen pixels: cell (x, y)
 * occupies the square starting at (originX + x * cellSize, originY + y * cellSize).
 * Immutable so the drawing thread can read it safely while the UI thread
 * replaces it during pan and zoom.
 */
final class Viewport {
    final float cellSize;
    final float originX;
    final float originY;

    Viewport(float cellSize, float originX, float originY) {
        this.cellSize = cellSize;
        this.originX = originX;
        this.originY = originY;
    }

    int cellX(float screenX) {
        return (int) Math.floor((screenX - originX) / cellSize);
    }

    int cellY(float screenY) {
        return (int) Math.floor((screenY - originY) / cellSize);
    }

    Viewport panBy(float dx, float dy) {
        return new Viewport(cellSize, originX + dx, originY + dy);
    }

    /** Zooms to {@code newCellSize}, keeping the board point under (focusX, focusY) in place. */
    Viewport zoomTo(float newCellSize, float focusX, float focusY) {
        float ratio = newCellSize / cellSize;
        return new Viewport(newCellSize,
                focusX - (focusX - originX) * ratio,
                focusY - (focusY - originY) * ratio);
    }
}
