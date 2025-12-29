package toffi.free.event;

/**
 * Created by @Weximus
 *
 * @created 25.12.2025
 */

public class EventRotate extends EventCancel {
    public double yaw, pitch;

    public EventRotate(double yaw, double pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }
}
