package ua.com.b.Life;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.ToggleButton;

public class LifeActivity extends Activity implements DrawThread.Listener {

    /** Static so the board survives screen rotation. */
    private static final LifeBoard board = new LifeBoard();

    private static final String STATE_CELL_SIZE = "cellSize";
    private static final String STATE_ORIGIN_X = "originX";
    private static final String STATE_ORIGIN_Y = "originY";

    /** Run speeds in generations per second; 0 means as fast as the display refreshes. */
    private static final int[] SPEEDS = {1, 2, 5, 10, 20, 30, 0};
    private static final int DEFAULT_SPEED_INDEX = 3; // 10 per second
    private static final String PREFS = "life";
    private static final String PREF_SPEED_INDEX = "speedIndex";

    private LifeSurfaceView lifeView;
    private ToggleButton runButton;
    private View stepButton;
    private View clearButton;
    private TextView textCounter;
    private TextView textRedCounter;
    private TextView textBlueCounter;
    private TextView textSpeed;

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
        textSpeed = findViewById(R.id.textSpeed);

        lifeView = new LifeSurfaceView(this, board, this);
        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_CELL_SIZE)) {
            lifeView.setViewport(new Viewport(
                    savedInstanceState.getFloat(STATE_CELL_SIZE),
                    savedInstanceState.getFloat(STATE_ORIGIN_X),
                    savedInstanceState.getFloat(STATE_ORIGIN_Y)));
        }
        LinearLayout top = findViewById(R.id.top);
        top.addView(lifeView);

        setUpSpeedBar();
    }

    private void setUpSpeedBar() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int index = prefs.getInt(PREF_SPEED_INDEX, DEFAULT_SPEED_INDEX);
        if (index < 0 || index >= SPEEDS.length) index = DEFAULT_SPEED_INDEX;

        SeekBar speedBar = findViewById(R.id.speedBar);
        speedBar.setMax(SPEEDS.length - 1);
        speedBar.setProgress(index);
        applySpeed(index);
        speedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                applySpeed(progress);
                prefs.edit().putInt(PREF_SPEED_INDEX, progress).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void applySpeed(int index) {
        int perSecond = SPEEDS[index];
        lifeView.setStepInterval(stepIntervalMs(perSecond));
        textSpeed.setText(perSecond == 0
                ? getString(R.string.speed_max)
                : getString(R.string.speed_per_second, perSecond));
    }

    /** Milliseconds between generations for a speed in generations per second (0 = max). */
    static long stepIntervalMs(int perSecond) {
        return perSecond == 0 ? 0 : 1000L / perSecond;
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
