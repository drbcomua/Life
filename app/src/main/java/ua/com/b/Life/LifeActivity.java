package ua.com.b.Life;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ToggleButton;

public class LifeActivity extends Activity implements DrawThread.Listener {

    /** Static so the board survives screen rotation. */
    private static final LifeBoard board = new LifeBoard();

    private static final String STATE_CELL_SIZE = "cellSize";
    private static final String STATE_ORIGIN_X = "originX";
    private static final String STATE_ORIGIN_Y = "originY";

    private LifeSurfaceView lifeView;
    private ToggleButton runButton;
    private View stepButton;
    private View clearButton;
    private TextView textCounter;
    private TextView textRedCounter;
    private TextView textBlueCounter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        runButton = findViewById(R.id.runButton);
        stepButton = findViewById(R.id.stepButton);
        clearButton = findViewById(R.id.clearButton);
        textCounter = findViewById(R.id.textCounter);
        textRedCounter = findViewById(R.id.textRedCounter);
        textBlueCounter = findViewById(R.id.textBlueCounter);

        lifeView = new LifeSurfaceView(this, board, this);
        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_CELL_SIZE)) {
            lifeView.setViewport(new Viewport(
                    savedInstanceState.getFloat(STATE_CELL_SIZE),
                    savedInstanceState.getFloat(STATE_ORIGIN_X),
                    savedInstanceState.getFloat(STATE_ORIGIN_Y)));
        }
        LinearLayout top = findViewById(R.id.top);
        top.addView(lifeView);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Viewport v = lifeView.getViewport();
        outState.putFloat(STATE_CELL_SIZE, v.cellSize);
        outState.putFloat(STATE_ORIGIN_X, v.originX);
        outState.putFloat(STATE_ORIGIN_Y, v.originY);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // The toggle restores its checked state itself; keep everything else in sync.
        applyRunning(runButton.isChecked());
    }

    public void onStepClick(View v) {
        lifeView.step();
    }

    public void onRunClick(View v) {
        applyRunning(runButton.isChecked());
    }

    public void onClearClick(View v) {
        board.clear();
        lifeView.redraw();
    }

    private void applyRunning(boolean running) {
        lifeView.setRunning(running);
        stepButton.setEnabled(!running);
        clearButton.setEnabled(!running);
    }

    @Override
    public void onFrame(int cells, int births, int deaths) {
        runOnUiThread(() -> {
            textCounter.setText(getString(R.string.count_cells, cells));
            textRedCounter.setText(getString(R.string.count_births, births));
            textBlueCounter.setText(getString(R.string.count_deaths, deaths));
        });
    }
}
