package ua.com.b.Life;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.SurfaceHolder;

/**
 * Renders the board onto the surface and advances generations.
 *
 * While running, it steps once per frame. Otherwise it sleeps until a redraw
 * or step is requested, so it uses no CPU while idle. Step requests are
 * counted, so taps on Step are never lost.
 *
 * Each frame that advances a generation shows the previous generation in
 * yellow, cells that die in blue and cells that are born in red.
 */
final class DrawThread extends Thread {

    interface Listener {
        /** Called on this thread after each frame. */
        void onFrame(int cells, int births, int deaths);
    }

    private final SurfaceHolder holder;
    private final LifeBoard board;
    private final Listener listener;

    private final Paint gridPaint = new Paint();
    private final Paint livePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint deathPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint birthPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // Guarded by "this".
    private boolean running;
    private boolean redrawRequested = true;
    private int pendingSteps;
    private boolean quit;

    DrawThread(SurfaceHolder holder, LifeBoard board, Listener listener, boolean running) {
        super("LifeDrawThread");
        this.holder = holder;
        this.board = board;
        this.listener = listener;
        this.running = running;
        gridPaint.setColor(Color.GRAY);
        livePaint.setColor(Color.YELLOW);
        deathPaint.setColor(Color.BLUE);
        birthPaint.setColor(Color.RED);
    }

    synchronized void setRunning(boolean running) {
        this.running = running;
        redrawRequested = true;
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
                boolean isRunning;
                synchronized (this) {
                    while (!quit && !running && !redrawRequested && pendingSteps == 0) wait();
                    if (quit) return;
                    isRunning = running;
                    advance = running || pendingSteps > 0;
                    if (!running && pendingSteps > 0) pendingSteps--;
                    redrawRequested = false;
                }

                Canvas canvas = holder.lockCanvas();
                if (canvas == null) {
                    // Surface is not ready or is going away; retry shortly.
                    synchronized (this) {
                        if (advance && !isRunning) pendingSteps++;
                        redrawRequested = true;
                        wait(16);
                    }
                    continue;
                }
                try {
                    int cellSize = LifeSurfaceView.cellSize(isRunning);
                    if (advance) {
                        LifeBoard.Generation g = board.step();
                        drawFrame(canvas, cellSize, g.before, g.deaths, g.births);
                        listener.onFrame(g.before.length, g.births.length, g.deaths.length);
                    } else {
                        long[] cells = board.snapshot();
                        drawFrame(canvas, cellSize, cells, null, null);
                        listener.onFrame(cells.length, 0, 0);
                    }
                } finally {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
        } catch (InterruptedException e) {
            // Asked to stop.
        }
    }

    private void drawFrame(Canvas canvas, int cellSize, long[] live, long[] deaths, long[] births) {
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        canvas.drawColor(Color.BLACK);
        for (int y = 0; y < height; y += cellSize) canvas.drawLine(0, y, width, y, gridPaint);
        for (int x = 0; x < width; x += cellSize) canvas.drawLine(x, 0, x, height, gridPaint);

        drawCells(canvas, cellSize, live, livePaint);
        if (deaths != null) drawCells(canvas, cellSize, deaths, deathPaint);
        if (births != null) drawCells(canvas, cellSize, births, birthPaint);
    }

    private static void drawCells(Canvas canvas, int cellSize, long[] cells, Paint paint) {
        float half = cellSize / 2f;
        float radius = half - 1;
        for (long cell : cells) {
            canvas.drawCircle(LifeBoard.keyX(cell) * cellSize + half,
                    LifeBoard.keyY(cell) * cellSize + half, radius, paint);
        }
    }
}
