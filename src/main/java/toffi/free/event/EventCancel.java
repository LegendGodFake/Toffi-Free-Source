package toffi.free.event;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 26.10.2025 15:14
 */

public class EventCancel {

    private boolean isCancel;

    public void cancel() {
        isCancel = true;
    }
    public boolean isCancel() {
        return isCancel;
    }
}
