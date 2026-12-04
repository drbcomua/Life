package ua.com.b.Life;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.SurfaceHolder;

/**
 * Renders the board onto the surface and advances generations.
 *
 * While running, it advances one generation every step interval (or every
 * frame when the interval is 0) and redraws in between only when asked, for
 * example while panning. While stopped, it sleeps until a redraw or step is
 * requested, so it uses no CPU when idle. Step requests are counted, so taps
 * on Step are never lost.
 *
 * Each frame that advances a generation shows the previous generation in
 * yellow, cells that die in blue and cells that are born in red. Redraws keep
 * showing those markers until the board changes.
 */
final class DrawThread extends Thread {

    interface Listener {
        /** Called on this thread after each frame. */
        void onFrame(int cells, int births, int deaths);
    }

    /** Grid lines are hidden below this cell size, where they would swamp the cells. */
    private static final float MIN_GRID_CELL_DP = 6f;
    /** Below this cell size, squares are drawn instead of circles. */
    private static final float MIN_CIRCLE_CELL_DP = 4f;

    private final SurfaceHolder holder;
    private final LifeBoard board;
    private final LifeSurfaceView view;
    private final Listener listener;
    private final float minGridCell;
    private final float minCircleCell;

    private final Paint gridPaint = new Paint();
    private final Paint livePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint deathPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint birthPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** Last frame drawn; reused for redraws while the board is unchanged. This thread only. */
    private LifeBoard.Generation lastFrame;

    // Guarded by "this".
    private boolean running;
    private long stepIntervalMs;
    private long nextStepAt;
    private boolean redrawRequested = true;
    private int pendingSteps;
    private boolean quit;

    DrawThread(SurfaceHolder holder, LifeBoard board, LifeSurfaceView view, Listener listener,
               boolean running, long stepIntervalMs) {
        super("LifeDrawThread");
        this.holder = holder;
        this.board = board;
        this.view = view;
        this.listener = listener;
        this.running = running;
        this.stepIntervalMs = stepIntervalMs;
        float density = view.getDensity();
        minGridCell = MIN_GRID_CELL_DP * density;
        minCircleCell = MIN_CIRCLE_CELL_DP * density;
        gridPaint.setColor(Color.GRAY);
        livePaint.setColor(Color.YELLOW);
        deathPaint.setColor(Color.BLUE);
        birthPaint.setColor(Color.RED);
    }

    synchronized void setRunning(boolean running) {
        this.running = running;
        nextStepAt = SystemClock.uptimeMillis();
        redrawRequested = true;
        notifyAll();
    }

    /** Time between generations while running; 0 means one per frame. */
    synchronized void setStepInterval(long ms) {
        stepIntervalMs = ms;
        nextStepAt = Math.min(nextStepAt, SystemClock.uptimeMillis() + ms);
        notifyAll();
    }

    synchronized void requestStep() {
        pendingSteps++;
        notifyAll();
    }

    synchronized void requestRedraw() {
        redrawRequested = true;
        notifyAll();
    }

    synchronized void quit() {
        quit = true;
        notifyAll();
    }

    @Override
    public void run() {
        try {
            while (true) {
                boolean advance;
                boolean manualStep;
                synchronized (this) {
                    while (true) {
                        if (quit) return;
                        long now = SystemClock.uptimeMillis();
                        boolean stepDue = running && now >= nextStepAt;
                        manualStep = !running && pendingSteps > 0;
                        if (stepDue || manualStep || redrawRequested) {
                            advance = stepDue || manualStep;
                            if (stepDue) nextStepAt = now + stepIntervalMs;
                            if (manualStep) pendingSteps--;
                            break;
                        }
                        if (running) wait(nextStepAt - now); else wait();
                    }
                    redrawRequested = false;
                }

                Canvas canvas = holder.lockCanvas();
                if (canvas == null) {
                    // Surface is not ready or is going away; retry shortly.
                    synchronized (this) {
                        if (manualStep) pendingSteps++;
                        else if (advance) nextStepAt = SystemClock.uptimeMillis();
                        redrawRequested = true;
                        wait(16);
                    }
                    continue;
                }
                try {
                    LifeBoard.Generation frame = advance ? board.step() : currentFrame();
                    lastFrame = frame;
                    drawFrame(canvas, view.getViewport(), frame.before, frame.deaths, frame.births);
                    listener.onFrame(frame.before.length, frame.births.length, frame.deaths.length);
                } finally {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
        } catch (InterruptedException e) {
            // Asked to stop.
        }
    }

    /** The last frame if the board has not changed since, else the current cells. */
    private LifeBoard.Generation currentFrame() {
        LifeBoard.Generation last = lastFrame;
        if (last != null && last.version == board.version()) return last;
        return board.current();
    }

    private void drawFrame(Canvas canvas, Viewport v, long[] live, long[] deaths, long[] births) {
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        float size = v.cellSize;
        canvas.drawColor(Color.BLACK);

        if (size >= minGridCell) {
            float startX = mod(v.originX, size);
            float startY = mod(v.originY, size);
            for (float y = startY; y < height; y += size) canvas.drawLine(0, y, width, y, gridPaint);
            for (float x = startX; x < width; x += size) canvas.drawLine(x, 0, x, height, gridPaint);
        }

        // Visible cell range, so off-screen cells cost nothing to draw.
        int minX = v.cellX(0), maxX = v.cellX(width);
        int minY = v.cellY(0), maxY = v.cellY(height);
        boolean circles = size >= minCircleCell;
        drawCells(canvas, v, live, livePaint, circles, minX, maxX, minY, maxY);
        drawCells(canvas, v, deaths, deathPaint, circles, minX, maxX, minY, maxY);
        drawCells(canvas, v, births, birthPaint, circles, minX, maxX, minY, maxY);
    }

    private static void drawCells(Canvas canvas, Viewport v, long[] cells, Paint paint, boolean circles,
                                  int minX, int maxX, int minY, int maxY) {
        float size = v.cellSize;
        float half = size / 2f;
        float radius = half * 0.9f;
        for (long cell : cells) {
            int x = LifeBoard.keyX(cell), y = LifeBoard.keyY(cell);
            if (x < minX || x > maxX || y < minY || y > maxY) continue;
            float left = v.originX + x * size;
            float top = v.originY + y * size;
            if (circles) {
                canvas.drawCircle(left + half, top + half, radius, paint);
            } else {
                canvas.drawRect(left, top, left + size, top + size, paint);
            }
        }
    }

    private static float mod(float value, float divisor) {
        float r = value % divisor;
        return r < 0 ? r + divisor : r;
    }
}
