package toffi.free;

import com.google.common.eventbus.EventBus;
import org.lwjgl.glfw.GLFW;
import toffi.free.altManager.AltManagerScreen;
import toffi.free.altManager.LastAccountConfig;
import toffi.free.drag.DragManager;
import toffi.free.drag.Dragging;
import toffi.free.module.api.Module;
import toffi.free.ui.clickGui.ClickGui;
import toffi.free.event.EventKey;
import toffi.free.module.api.Manager;
import toffi.free.ui.backGround.BackGroundFrontend;
import toffi.free.ui.backGround.BackGroundManager;
import toffi.free.util.IMinecraft;
import toffi.free.util.aura.FreerotationHelper;
import toffi.free.util.aura.RotationService;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 24.10.2025 13:38
 */

/**
 ████████╗░█████╗░███████╗███████╗██╗
 ╚══██╔══╝██╔══██╗██╔════╝██╔════╝██║
 ░░░██║░░░██║░░██║█████╗░░█████╗░░██║
 ░░░██║░░░██║░░██║██╔══╝░░██╔══╝░░██║
 ░░░██║░░░╚█████╔╝██║░░░░░██║░░░░░██║
 ░░░╚═╝░░░░╚════╝░╚═╝░░░░░╚═╝░░░░░╚═╝
 **/

public class Toffi implements IMinecraft {

    /* client */
    public static String NAME = "Toffi Free";
    public static String VERSION = "0.1";

    /* owned class */
    public static Toffi instance;

    /* event manager */
    public EventBus eventBus = new EventBus();

    /* managers */
    public Manager manager;
    public BackGroundManager backGroundManager;

    /* screen */
    public ClickGui clickGui;
    public BackGroundFrontend backGroundFrontend;
    public AltManagerScreen altManagerScreen;

    /* other */
    public LastAccountConfig lastAccountConfig;

    /* auth data */
    public int uid;
    public String login = "Weximus";

    public Toffi() {
        instance = this;

        initManager();
        initScreen();
        initRotation();
        loadDragging();
        initOther();

        eventBus.register(this);
    }

    private void initOther() {
        try {
            lastAccountConfig = new LastAccountConfig();
            lastAccountConfig.init();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initManager() {
        manager = new Manager();
        manager.initModule();

        backGroundManager = new BackGroundManager();
        backGroundManager.init();
    }

    private void initScreen() {
        clickGui = new ClickGui();
        backGroundFrontend = new BackGroundFrontend();
        altManagerScreen = new AltManagerScreen();
    }

    private void initRotation() {
        new RotationService();
        new FreerotationHelper();
    }

    /* create and load dragging */
    public Dragging createDrag(Module module, String name, float x, float y) {
        DragManager.draggables.put(name, new Dragging(module, name, x, y));
        return DragManager.draggables.get(name);
    }

    private void loadDragging() {
        DragManager.load();
    }

    /* render background image */
    public void drawBackGround() {
        backGroundManager.drawBackGroundInSelect();
    }

    /* init key handler */
    EventKey eventKey = new EventKey();

    public void initKey(int key) {
        eventKey.key = key;
        eventBus.post(eventKey);

        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            mc.displayGuiScreen(clickGui);
        }
    }
}
