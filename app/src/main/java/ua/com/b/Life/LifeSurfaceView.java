package ua.com.b.Life;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/**
 * Shows the board and lets the user toggle cells by tapping while the
 * simulation is stopped. Owns the {@link DrawThread} for the lifetime of
 * the surface.
 */
@SuppressLint("ViewConstructor")
public class LifeSurfaceView extends SurfaceView implements SurfaceHolder.Callback {

    private static final int CELL_SIZE = 32;
    /** The board zooms out while running to show more of it. */
    private static final int CELL_SIZE_RUNNING = 16;

    private final LifeBoard board;
    private final DrawThread.Listener listener;
    private DrawThread drawThread; // UI thread only
    private boolean running;       // UI thread only

    public LifeSurfaceView(Context context, LifeBoard board, DrawThread.Listener listener) {
        super(context);
        this.board = board;
        this.listener = listener;
        getHolder().addCallback(this);
    }

    static int cellSize(boolean running) {
        return running ? CELL_SIZE_RUNNING : CELL_SIZE;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!running) {
                    int size = cellSize(false);
                    board.toggle((int) Math.floor(event.getX() / size), (int) Math.floor(event.getY() / size));
                    redraw();
                }
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    public void setRunning(boolean running) {
        this.running = running;
        if (drawThread != null) drawThread.setRunning(running);
    }

    public void step() {
        if (drawThread != null) drawThread.requestStep();
    }

    public void redraw() {
        if (drawThread != null) drawThread.requestRedraw();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        drawThread = new DrawThread(holder, board, listener, running);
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
