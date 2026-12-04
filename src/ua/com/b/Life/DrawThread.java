package ua.com.b.Life;

import android.content.res.Resources;
import android.graphics.*;
import android.view.SurfaceHolder;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ToggleButton;

import java.util.Vector;

/**
 * Created with IntelliJ IDEA.
 * User: Dmitry
 * Date: 08.08.13
 * Time: 1:46
 * To change this template use File | Settings | File Templates.
 */
public class DrawThread extends Thread{
    private boolean runFlag = false;
    private boolean stepFlag = false;
    private SurfaceHolder surfaceHolder;
    //private long prevTime;
    private int redDot;
    private int blueDot;
    private int yellowDot;
    LifeSurfaceView top;

    public DrawThread(SurfaceHolder surfaceHolder, Resources resources, LifeSurfaceView lsv){
        this.surfaceHolder = surfaceHolder;

        top = lsv;

        // сохраняем текущее время
        //prevTime = System.currentTimeMillis();
    }

    public void setRunning(boolean run) {
        runFlag = run;
    }

    public void setStepping(boolean step) {
        stepFlag = step;
    }

    int rnd256() {
        double d = Math.random()*256;
        return (int)d;
    }

    @Override
    public void run() {
        Canvas canvas;
        final LifeActivity lifeActivity = (LifeActivity)top.parent;
        Button stepButton = (Button)lifeActivity.findViewById(R.id.stepButton);
        ToggleButton runButton = (ToggleButton)lifeActivity.findViewById(R.id.runButton);

        while (runFlag) {
            // получаем текущее время и вычисляем разницу с предыдущим
            // сохраненным моментом времени
//            long now = System.currentTimeMillis();
//            long elapsedTime = now - prevTime;

            yellowDot = blueDot = redDot = 0;

//            if (elapsedTime > 300){
                // если прошло больше 30 миллисекунд - сохраним текущее время
//                prevTime = now;
//            }
            canvas = null;
            try {
                if(top.somethingGoesOn) top.gridSize=16;
                else top.gridSize=32;
                // получаем объект Canvas и выполняем отрисовку
                canvas = surfaceHolder.lockCanvas(null);
                synchronized (surfaceHolder) {
                //    canvas.drawColor(Color.BLACK);
                //    canvas.drawBitmap(picture, matrix, null);
                    //    int m = Math.min(width, height);
                    //    Canvas canvas = new Canvas();
                    //LifeSurfaceView top = (LifeSurfaceView) findViewById(callerID);
                    Paint paint = new Paint();
                        //paint.setColor(Color.rgb(rnd256(),rnd256(),rnd256()));
                    paint.setColor(Color.BLACK);
                    try {
                        canvas.drawRect(0, 0, top.myWidth, top.myHeight, paint);
                    } catch (NullPointerException e) {
                        System.out.println(e.getStackTrace());
                    }
                    paint.setColor(Color.GRAY);
                    //
                    for(int i=0; i<top.myHeight; i+=top.gridSize) {
                        try {
                            canvas.drawLine(0, i, top.myWidth, i, paint);
                        } catch (NullPointerException e) {
                            System.out.println(e.getStackTrace());
                        }
                    }
                    for(int i=0; i<top.myWidth; i+=top.gridSize) {
                        try {
                            canvas.drawLine(i, 0, i, top.myHeight, paint);
                        } catch (NullPointerException e) {
                            System.out.println(e.getStackTrace());
                        }
                    }
                    paint.setColor(Color.YELLOW);
                    final int halfGrid = top.gridSize/2;
                    Vector<Dot> myDots = new Vector<Dot>(lifeActivity.dots); // attempt to overcome java.util.ConcurrentModificationException
                    for(Dot elem: myDots) {
                        ++yellowDot;
                        try {
                            canvas.drawCircle(elem.x*top.gridSize+halfGrid, elem.y*top.gridSize+halfGrid, halfGrid-1, paint);
                        } catch (NullPointerException e) {
                            System.out.println(e.getStackTrace());
                        }
                    }

                    //if (stepButton.isChecked() || runButton.isChecked()) {
                    if (top.somethingGoesOn || stepFlag) {
                        lifeActivity.updateDotsArea();
                        for (int i = lifeActivity.minDotsX-1; i <= lifeActivity.maxDotsX+1; ++i)
                            for (int j = lifeActivity.minDotsY-1; j <= lifeActivity.maxDotsY+1; ++j) {
                                switch (countNeighbours(i, j)) {
                                    case 2:
                                        break;
                                    case 3:
                                        if (!dotAt(i, j)) lifeActivity.newDots.add(new Dot(i, j));
                                        break;
                                    default:
                                        if (dotAt(i, j)) lifeActivity.delDots.add(new Dot(i, j));
                                        break;
                                }
                            }
                        //stepFlag = false;
                    }
                    paint.setColor(Color.BLUE);
                    for(Dot elem: lifeActivity.delDots) {
                        try {
                            canvas.drawCircle(elem.x*top.gridSize+halfGrid,elem.y*top.gridSize+halfGrid,halfGrid-1,paint);
                            ++blueDot;
                        } catch (NullPointerException e) {
                            System.out.println(e.getStackTrace());
                        }
                        deleteAt(elem.x, elem.y);
                        //top.delDots.remove(elem);
                    }
                    lifeActivity.delDots.removeAllElements();
                    paint.setColor(Color.RED);
                    for(Dot elem: lifeActivity.newDots) {
                        try {
                            canvas.drawCircle(elem.x*top.gridSize+halfGrid,elem.y*top.gridSize+halfGrid,halfGrid-1,paint);
                            ++redDot;
                        } catch (NullPointerException e) {
                            System.out.println(e.getStackTrace());
                        }
                        lifeActivity.dots.add(new Dot(elem.x, elem.y));
                        //top.newDots.remove(elem);
                    }
                    lifeActivity.newDots.removeAllElements();
                    lifeActivity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            TextView textCounter = (TextView)lifeActivity.findViewById(R.id.textCounter);
                            textCounter.setText(String.valueOf(yellowDot));

                            TextView textBlueCounter = (TextView)lifeActivity.findViewById(R.id.textBlueCounter);
                            textBlueCounter.setText(" - " + String.valueOf(blueDot));

                            TextView textRedCounter = (TextView)lifeActivity.findViewById(R.id.textRedCounter);
                            textRedCounter.setText(" + " + String.valueOf(redDot));
                        }
                    });

                }
            }
            finally {
                if (canvas != null) {
                    // отрисовка выполнена. выводим результат на экран
                    surfaceHolder.unlockCanvasAndPost(canvas);
                }
            }
            try {
                if(!top.somethingGoesOn) sleep(10);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            // continue drawing only if button is checked
            //runFlag = runButton.isChecked();
            //runFlag = top.somethingGoesOn;
            //runFlag = false;
            stepFlag = false;
        }
    }

    public int countNeighbours(int x, int y) {
        int count = 0;
        for (Dot el: top.parent.dots)
            if(Math.abs(el.x-x)<=1 && Math.abs(el.y-y)<=1 && !(el.x==x && el.y==y)) count++;
        return count;
    }

    public boolean dotAt(int x, int y) {
        for (Dot el: top.parent.dots)
            if(el.x==x && el.y==y) return true;
        return false;
    }

    public void deleteAt(int x, int y) {
        for (Dot el: top.parent.dots)
            if(el.x==x && el.y==y) {
                top.parent.dots.remove(el);
                break;
            }
    }
}