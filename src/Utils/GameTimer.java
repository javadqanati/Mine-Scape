
package Utils;

import java.text.DecimalFormat;

public class GameTimer {
    private final double startSeconds;
    private double remainingTime;

    private final DecimalFormat df = new DecimalFormat("#0");
    private volatile boolean frozen = false;

    private long lastUpdateTime;

    public GameTimer(double startSeconds) {
        this.startSeconds = startSeconds;
        this.remainingTime = startSeconds;
        this.lastUpdateTime = System.nanoTime();
    }

    public void update(boolean isPlaying) {

        long currentTime = System.nanoTime();

        double deltaTime =
                (currentTime - lastUpdateTime) / 1_000_000_000.0;

        lastUpdateTime = currentTime;

        if (!isPlaying || isFinished() || frozen) return;

        remainingTime -= deltaTime;

        if (remainingTime < 0) {
            remainingTime = 0;
        }
    }

    public void freezeTime() {
        frozen = true;
        lastUpdateTime = System.nanoTime();
    }

    public void unfreezeTime() {
        frozen = false;
        lastUpdateTime = System.nanoTime();
    }

    public boolean isFinished() {
        return remainingTime <= 0;
    }

    public void reset() {
        remainingTime = startSeconds;
        lastUpdateTime = System.nanoTime();
    }

    public String getFormatted() {
        return df.format(remainingTime) + "s";
    }

    public double getRemainingSeconds() {
        return remainingTime;
    }

    public void addTime(double s) { remainingTime += s; }
}
