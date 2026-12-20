package balintpuddle.time;

import balintpuddle.io.Camera;
import balintpuddle.io.gui.GuiHandler;
import balintpuddle.io.input.Input;

import java.util.Timer;
import java.util.TimerTask;

public class Tick {
    public static void start() {
        Timer timer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                everyTick();
            }
        };

        timer.schedule(task, 0, 20);
    }

    public static void everyTick() {
        Input.checkKeys();
        if (Input.dragging) {
            Input.moveComponentToMouse();
        }
        else if (Input.panning) {
            Input.panToMouse();
        }
        GuiHandler.cordsLabel.setText(Camera.x + " " + Camera.y);
    }
}
