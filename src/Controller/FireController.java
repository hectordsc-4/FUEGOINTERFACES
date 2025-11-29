package Controller;

import Model.FireModel;
import View.FireView;

public class FireController {
    private final FireModel model;
    private final FireView view;
    private boolean running;

    public FireController(FireModel model, FireView view) {
        this.model = model;
        this.view = view;
        this.running = false;
    }

    public void startAnimation() {
        running = true;
        Thread animationThread = new Thread(() -> {
            while (running) {
                long startTime = System.currentTimeMillis();

                updateModel();
                updateView();

                long elapsed = System.currentTimeMillis() - startTime;
                long sleepTime = Math.max(0, 40 - elapsed);

                try {
                    Thread.sleep(sleepTime);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        animationThread.setDaemon(true);
        animationThread.start();
    }

    public void stopAnimation() {
        running = false;
    }

    private void updateModel() {
        model.updateFire();
    }

    private void updateView() {
        view.renderFireFrame();
    }
}