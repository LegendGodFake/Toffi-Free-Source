package toffi.free.module.impl.player;

import com.google.common.eventbus.Subscribe;
import net.minecraft.client.settings.PointOfView;
import toffi.free.event.EventKey;
import toffi.free.event.EventUpdate;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;
import toffi.free.module.settings.BooleanOption;
import toffi.free.util.aura.Rotation;
import toffi.free.util.aura.RotationService;

public class FreeLock extends Module {

    private final BooleanOption thirdPerson = new BooleanOption("Включать 3 лицо", true);

    private boolean enabled;
    private float savedYaw;
    private float savedPitch;
    private float lockYaw;
    private float lockPitch;

    public FreeLock() {
        super("FreeLock", Category.PLAYER);
        add(thirdPerson);
    }

    @Subscribe
    public void onKey(EventKey event) {
    }

    private void lockCamera() {
        savedYaw = mc.player.rotationYaw;
        savedPitch = mc.player.rotationPitch;

        lockYaw = savedYaw;
        lockPitch = savedPitch;

        if (thirdPerson.get()) {
            mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_BACK);
        }
    }

    private void restoreCamera() {
        if (thirdPerson.get()) {
            mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
        }
    }

    @Subscribe
    public void onUpdate(EventUpdate event) {
        if (enabled) {
            Rotation rotation = new Rotation(lockYaw, lockPitch);
            RotationService.update(rotation, 360, 360, 0, 5);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        enabled = false;
        restoreCamera();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        enabled = true;
        lockCamera();
        savedYaw = mc.player.rotationYaw;
        savedPitch = mc.player.rotationPitch;
    }
}