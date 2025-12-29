package toffi.free.event;

import net.minecraft.network.IPacket;

/**
 * Created by @Weximus
 *
 * @created 26.12.2025
 */

public class EventPacket extends EventCancel {

    public IPacket<?> packet;
    public Type type;

    public boolean isSend() {
        return type == Type.SEND;
    }

    public boolean isReceive() {
        return type == Type.RECEIVE;
    }

    public enum Type {
        RECEIVE, SEND
    }

    public EventPacket(IPacket<?> packet, Type type) {
        this.packet = packet;
        this.type = type;
    }
}
