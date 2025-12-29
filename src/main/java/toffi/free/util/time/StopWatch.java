package toffi.free.util.time;

/**
 * Created by @Weximus
 *
 * @created 26.12.2025
 */

public class StopWatch {
    public long lastMS = System.currentTimeMillis();
    public void reset() {
        lastMS = System.currentTimeMillis();
    }
    public boolean isReached(long time) {
        return System.currentTimeMillis() - lastMS > time;
    }
    public void setLastMS(long newValue) {
        lastMS = System.currentTimeMillis() + newValue;
    }
    public void setTime(long time) {
        lastMS = time;
    }
    public boolean finished(final double delay) {
        return System.currentTimeMillis() - delay >= lastMS;
    }
    public long getTime() {
        return System.currentTimeMillis() - lastMS;
    }
    public boolean isRunning() {
        return System.currentTimeMillis() - lastMS <= 0;
    }
    public boolean hasTimeElapsed() {
        return lastMS < System.currentTimeMillis();
    }
    public long getRemainingSeconds() {
        long remaining = lastMS - System.currentTimeMillis();
        return remaining > 0 ? remaining / 1000 : 0;
    }

    public long getRemMS() {
        long remaining = lastMS - System.currentTimeMillis();
        return Math.max(0, remaining);
    }
}
