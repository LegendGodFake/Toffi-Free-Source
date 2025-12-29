package toffi.free.module.impl.combat;

import com.google.common.eventbus.Subscribe;
import net.minecraft.network.play.server.SEntityVelocityPacket;
import toffi.free.event.EventPacket;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;

public class Velocity extends Module {
    
    public Velocity() {
        super("Velocity", Category.COMBAT);
    }

    public int ticks = 0;

    @Subscribe
    public void onPacket(EventPacket e) {
        if (mc.player == null) return;
        if (e.isReceive()) {
            if (e.packet instanceof SEntityVelocityPacket p && p.getEntityID() != mc.player.getEntityId()) return;

            if (e.packet instanceof SEntityVelocityPacket) {
                e.cancel();
            }
        }
    }
}