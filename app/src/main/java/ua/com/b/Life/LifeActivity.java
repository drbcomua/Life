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
        LinearLayout top = findViewById(R.id.top);
        top.addView(lifeView);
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
            textCounter.setText(String.valueOf(cells));
            textRedCounter.setText(" + " + births);
            textBlueCounter.setText(" - " + deaths);
        });
    }
}
