package toffi.free.event;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 26.10.2025 13:05
 */

public class EventMotion {

    public double x, y, z;
    public float yaw, pitch;
    public boolean onGround;

    public Runnable postMotion;
}
