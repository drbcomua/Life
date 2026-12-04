package ua.com.b.Life;

import android.content.Context;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Button;
import android.widget.ToggleButton;

import static java.lang.Math.max;

/**
 * Created with IntelliJ IDEA.
 * User: Dmitry
 * Date: 08.08.13
 * Time: 1:42
 * To change this template use File | Settings | File Templates.
 */
public class LifeSurfaceView extends SurfaceView implements SurfaceHolder.Callback {
    private DrawThread drawThread;
    int myHeight, myWidth;
    int myID = 0;
    int gridSize=32;
    public boolean somethingGoesOn = false;
    // int myX=12, myY=12;  // yellow circle coords
    LifeActivity parent;
    //boolean edit = true;
    public LifeSurfaceView(Context context) {
        super(context);
        getHolder().addCallback(this);
        setId(myID);
        parent = (LifeActivity)context;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                break;
            case MotionEvent.ACTION_DOWN:
                Button sb = (Button)parent.findViewById(R.id.stepButton);
                ToggleButton rb = (ToggleButton)parent.findViewById(R.id.runButton);
                if(!somethingGoesOn){
                    int myX = (int)(event.getX()/gridSize);
                    int myY = (int)(event.getY()/gridSize);
                    changeDotState(myX, myY);
                    run();
                }
                //run(); // touch screen when Step is ON acts like click on step button without
                break;
        }
        return super.onGenericMotionEvent(event);    //To change body of overridden methods use File | Settings | File Templates.
    }

    public void run() {
        //drawThread.setRunning(true);
        //drawThread.run();
    }

    public void step() {
        drawThread.setStepping(true);
        //drawThread.run();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);    //To change body of overridden methods use File | Settings | File Templates.
        myHeight = getMeasuredHeight();
        myWidth = getMeasuredWidth();
        //myWidth = myHeight = max(getMeasuredHeight(), getMeasuredWidth());
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        //To change body of implemented methods use File | Settings | File Templates.
        drawThread = new DrawThread(getHolder(), getResources(), this);
        drawThread.setRunning(true);
        drawThread.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        //To change body of implemented methods use File | Settings | File Templates.
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        //To change body of implemented methods use File | Settings | File Templates.
        boolean retry = true;
        // завершаем работу потока
        drawThread.setRunning(false);
        while (retry) {
            try {
                drawThread.join();
                retry = false;
            } catch (InterruptedException e) {
                // если не получилось, то будем пытаться еще и еще
            }
        }
    }

    public void changeDotState(int x, int y) {
        for (Dot element: parent.dots) {
            if(element.x == x && element.y == y) {
                parent.dots.remove(element);
                //delDots.add(new Dot(x,y));
                return;
            }
        }
        parent.dots.add(new Dot(x, y));
    }
}
