package ua.com.b.Life;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/**
 * Shows the board. Tap toggles a cell (while stopped), drag pans and pinch
 * zooms (at any time). Owns the {@link DrawThread} for the lifetime of the
 * surface.
 */
@SuppressLint("ViewConstructor")
public class LifeSurfaceView extends SurfaceView implements SurfaceHolder.Callback {

    static final float DEFAULT_CELL_DP = 20f;
    private static final float MIN_CELL_DP = 2f;
    private static final float MAX_CELL_DP = 96f;

    private final LifeBoard board;
    private final DrawThread.Listener listener;
    private final float density;
    private final GestureDetector gestureDetector;
    private final ScaleGestureDetector scaleDetector;

    private volatile Viewport viewport;
    private DrawThread drawThread; // UI thread only
    private boolean running;       // UI thread only
    private long stepIntervalMs;   // UI thread only

    public LifeSurfaceView(Context context, LifeBoard board, DrawThread.Listener listener) {
        super(context);
        this.board = board;
        this.listener = listener;
        density = context.getResources().getDisplayMetrics().density;
        viewport = new Viewport(DEFAULT_CELL_DP * density, 0, 0);
        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                if (!running && !scaleDetector.isInProgress()) {
                    Viewport v = viewport;
                    board.toggle(v.cellX(e.getX()), v.cellY(e.getY()));
                    redraw();
                }
                performClick();
                return true;
            }

            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float dx, float dy) {
                setViewport(viewport.panBy(-dx, -dy));
                return true;
            }
        });
        // No double-tap gestures: otherwise the second of two quick taps is
        // reported as a double tap instead of a tap and the cell is not toggled.
        gestureDetector.setOnDoubleTapListener(null);
        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                Viewport v = viewport;
                float size = clamp(v.cellSize * detector.getScaleFactor(),
                        MIN_CELL_DP * density, MAX_CELL_DP * density);
                setViewport(v.zoomTo(size, detector.getFocusX(), detector.getFocusY()));
                return true;
            }
        });
        getHolder().addCallback(this);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    @SuppressLint("ClickableViewAccessibility") // performClick() is called from onSingleTapUp
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    Viewport getViewport() {
        return viewport;
    }

    void setViewport(Viewport viewport) {
        this.viewport = viewport;
        redraw();
    }

    float getDensity() {
        return density;
    }

    public void setRunning(boolean running) {
        this.running = running;
        if (drawThread != null) drawThread.setRunning(running);
    }

    /** Time between generations while running; 0 means one per frame. */
    public void setStepInterval(long ms) {
        stepIntervalMs = ms;
        if (drawThread != null) drawThread.setStepInterval(ms);
    }

    public void step() {
        if (drawThread != null) drawThread.requestStep();
    }

    public void redraw() {
        if (drawThread != null) drawThread.requestRedraw();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        drawThread = new DrawThread(holder, board, this, listener, running, stepIntervalMs);
        drawThread.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        redraw();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        DrawThread thread = drawThread;
        drawThread = null;
        thread.quit();
        boolean interrupted = false;
        while (true) {
            try {
                thread.join();
                break;
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted) Thread.currentThread().interrupt();
    }
}
