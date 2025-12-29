package toffi.free.module.api;

import com.google.common.eventbus.Subscribe;
import net.minecraft.client.Minecraft;
import toffi.free.Toffi;
import toffi.free.event.EventKey;
import toffi.free.module.impl.combat.*;
import toffi.free.module.impl.misc.ItemScroller;
import toffi.free.module.impl.movement.*;
import toffi.free.module.impl.player.AntiPush;
import toffi.free.module.impl.player.ClickPearl;
import toffi.free.module.impl.player.FreeLock;
import toffi.free.module.impl.player.InventoryMove;
import toffi.free.module.impl.visual.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Create by Weximus
 * @author Weximus
 * @version 1.0
 * @since 24.10.2025 13:43
 */

public class Manager {

    public List<Module> modules = new ArrayList<>();

    public KillAura killAura;
    public AntiBot antiBot;
    public AntiPush antiPush;
    public ItemScroller itemScroller;
    public Freezing freezing;
    public Sprint sprint;
    public AutoPotion autoPotion;
    public ViewModel viewModel;

    public void initModule() {
        modules.add(killAura = new KillAura());
        modules.add(antiBot = new AntiBot());
        modules.add(antiPush = new AntiPush());
        modules.add(itemScroller = new ItemScroller());
        modules.add(freezing = new Freezing());
        modules.add(sprint = new Sprint());
        modules.add(autoPotion = new AutoPotion());
        modules.add(viewModel = new ViewModel());
        modules.add(new AutoTotem());
        modules.add(new NoRender());
        modules.add(new FreeLock());
        modules.add(new InventoryMove());
        modules.add(new ClickPearl());
        modules.add(new Velocity());
        modules.add(new AutoArmor());
        modules.add(new Fly());
        modules.add(new Hud());
        modules.add(new TriggerBot());

        Toffi.instance.eventBus.register(this);
    }

    @Subscribe
    public void onKeyToggle(EventKey eventKey) {
        if (Minecraft.getInstance().currentScreen != null) return;

        for (Module f : modules) {
            if (eventKey.key == f.key) {
                f.toggle();
            }
        }
    }
}
