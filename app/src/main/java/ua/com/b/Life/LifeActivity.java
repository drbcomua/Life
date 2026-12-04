package ua.com.b.Life;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ToggleButton;

import java.util.Vector;

/**
 * Created with IntelliJ IDEA.
 * User: Dmitry
 * Date: 07.08.13
 * Time: 19:16
 * To change this template use File | Settings | File Templates.
 */
public class LifeActivity extends Activity {
    static Vector<Dot> dots;
    static Vector<Dot> delDots; // deleted dots
    static Vector<Dot> newDots; // new dots
    LifeSurfaceView lsv;
    public int minDotsX, minDotsY, maxDotsX, maxDotsY;

    public void updateDotsArea() {
        boolean first=true;
        for(Dot elem: dots) {
            if (first) {
                minDotsX = maxDotsX = elem.x;
                minDotsY = maxDotsY = elem.y;
                first = false;
            } else {
                if (elem.x < minDotsX) minDotsX = elem.x;
                else if (elem.x > maxDotsX) maxDotsX = elem.x;
                if (elem.y < minDotsY) minDotsY = elem.y;
                else if (elem.y > maxDotsY) maxDotsY = elem.y;
            }
        }
    }

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (dots == null) {
            dots = new Vector<Dot>();
            delDots = new Vector<Dot>();
            newDots = new Vector<Dot>();
        }
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.main);
        LinearLayout top = (LinearLayout)findViewById(R.id.top);
        lsv = new LifeSurfaceView(this);
        top.addView(lsv);
        //final boolean customTitle= requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
        //setContentView(new LifeSurfaceView(this));
        //TextView textView = new TextView(this);
        //textView.setText("Game of Life");
    }

    public void onStepClick(View sb) {
        //boolean state = ((ToggleButton)tb).isChecked();
        //lsv.somethingGoesOn = ((ToggleButton)sb).isChecked();
        //findViewById(R.id.runButton).setEnabled(!lsv.somethingGoesOn);
        lsv.step();
    }

    public void onRunClick(View rb) {
        //boolean state = ((ToggleButton)tb).isChecked();
        lsv.somethingGoesOn = ((ToggleButton)rb).isChecked();
        findViewById(R.id.stepButton).setEnabled(!lsv.somethingGoesOn);
        findViewById(R.id.clearButton).setEnabled(!lsv.somethingGoesOn);
        lsv.run();
    }

    public void onClearClick(View cb) {
        dots.removeAllElements();
    }

    //    int m = Math.min(width, height);
    //    Canvas canvas = new Canvas();
    //    Paint paint = new Paint();
    //    paint.setColor(Color.GRAY);
    //
    //    for(int i=0; i<m; ++i)
    //        canvas.drawPoint(i, i, paint);
    //
    //    TextureView textureView = (TextureView) findViewById(R.id.textureView);
    //    textureView.unlockCanvasAndPost(canvas);

}