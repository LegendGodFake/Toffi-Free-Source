package toffi.free.ui.backGround;

import net.minecraft.util.ResourceLocation;
import toffi.free.Toffi;
import toffi.free.util.IMinecraft;
import toffi.free.util.render.RenderUtil2D;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by @Weximus
 *
 * @created 25.12.2025
 */

public class BackGroundManager implements IMinecraft {

    List<BackGround> backGrounds = new ArrayList<>();

    public String currentBackResource = "client/images/backGround/backGround_1.jpg";

    public void drawBackGroundInSelect() {
        RenderUtil2D.drawImage(new ResourceLocation(currentBackResource), 0, 0, sr.getScaledWidth(), sr.getScaledHeight(), -1);
    }

    public void init() {
        backGrounds.clear();

        backGrounds.add(new BackGround("Фон 1", "client/images/backGround/backGround_1.jpg"));
        backGrounds.add(new BackGround("Фон 2", "client/images/backGround/backGround_2.jpg"));
        backGrounds.add(new BackGround("Фон 3", "client/images/backGround/backGround_3.jpg"));
    }
}
