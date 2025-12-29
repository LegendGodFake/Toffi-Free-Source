package toffi.free.module.impl.combat;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPlayerListItemPacket;
import net.minecraft.util.math.vector.Vector3d;
import toffi.free.Toffi;
import toffi.free.event.EventPacket;
import toffi.free.event.EventUpdate;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AntiBot extends Module {

    private final Map<UUID, PlayerData> playerDataMap = new ConcurrentHashMap<>();
    private final Set<UUID> suspectedPlayers = ConcurrentHashMap.newKeySet();
    private final Set<UUID> confirmedBots = ConcurrentHashMap.newKeySet();

    public AntiBot() {
        super("AntiBot", Category.COMBAT);
    }

    @Subscribe
    private void onUpdate(EventUpdate e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null || mc.player == null) return;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;

            UUID uuid = player.getUniqueID();
            PlayerData data = playerDataMap.computeIfAbsent(uuid, k -> new PlayerData(uuid));

            data.incrementTicks();

            if (suspectedPlayers.contains(uuid)) {
                BotChecker checker = new BotChecker(player, data);
                if (checker.check()) {
                    confirmedBots.add(uuid);
                    data.markAsBot();
                }
                suspectedPlayers.remove(uuid);
            }

            Vector3d currentPos = player.getPositionVec();
            data.updatePosition(currentPos);
        }

        if (mc.player.ticksExisted % 100 == 0) {
            cleanup();
        }
    }

    @Subscribe
    private void onPacket(EventPacket e) {
        if (e.packet instanceof SPlayerListItemPacket) {
            SPlayerListItemPacket packet = (SPlayerListItemPacket) e.packet;

            if (packet.getAction() == SPlayerListItemPacket.Action.ADD_PLAYER) {
                for (SPlayerListItemPacket.AddPlayerData entry : packet.getEntries()) {
                    GameProfile profile = entry.getProfile();
                    UUID uuid = profile.getId();

                    if (confirmedBots.contains(uuid) || suspectedPlayers.contains(uuid)) {
                        continue;
                    }

                    boolean invalid = profile.getProperties().isEmpty() ||
                            entry.getPing() > 1000 ||
                            entry.getPing() < 0;

                    if (invalid) {
                        suspectedPlayers.add(uuid);
                    }
                }
            } else if (packet.getAction() == SPlayerListItemPacket.Action.REMOVE_PLAYER) {
                for (SPlayerListItemPacket.AddPlayerData entry : packet.getEntries()) {
                    UUID uuid = entry.getProfile().getId();
                    removePlayerData(uuid);
                }
            }
        }
    }

    private static class PlayerData {
        private final UUID uuid;
        private Vector3d lastPosition;
        private long lastMoveTime;
        private int ticksExisted;
        private boolean markedAsBot;

        public PlayerData(UUID uuid) {
            this.uuid = uuid;
            this.lastPosition = Vector3d.ZERO;
            this.lastMoveTime = System.currentTimeMillis();
            this.ticksExisted = 0;
            this.markedAsBot = false;
        }

        public void updatePosition(Vector3d newPosition) {
            this.lastPosition = newPosition;
            this.lastMoveTime = System.currentTimeMillis();
        }

        public void incrementTicks() {
            this.ticksExisted++;
        }

        public UUID getUuid() { return uuid; }
        public Vector3d getLastPosition() { return lastPosition; }
        public long getLastMoveTime() { return lastMoveTime; }
        public int getTicksExisted() { return ticksExisted; }
        public boolean isMarkedAsBot() { return markedAsBot; }
        public void markAsBot() { this.markedAsBot = true; }
        public void unmarkAsBot() { this.markedAsBot = false; }
    }

    private static class BotChecker {
        private final PlayerEntity player;
        private final PlayerData data;

        public BotChecker(PlayerEntity player, PlayerData data) {
            this.player = player;
            this.data = data;
        }

        public boolean check() {
            if (checkHealth()) return true;
            if (checkArmor()) return true;
            if (checkUUID()) return true;
            if (checkExistenceTime()) return true;
            if (checkMovement()) return true;
            if (checkPing()) return true;
            if (checkProfile()) return true;
            return false;
        }

        private boolean checkHealth() {
            return player.getHealth() <= 0;
        }

        private boolean checkArmor() {
            int armorCount = 0;
            for (EquipmentSlotType slot : EquipmentSlotType.values()) {
                if (slot.getSlotType() == EquipmentSlotType.Group.ARMOR) {
                    ItemStack armor = player.getItemStackFromSlot(slot);
                    if (!armor.isEmpty()) {
                        armorCount++;
                    }
                }
            }
            return armorCount == 4;
        }

        private boolean checkUUID() {
            return !player.getUniqueID().equals(PlayerEntity.getOfflineUUID(player.getName().getString()));
        }

        private boolean checkExistenceTime() {
            return data.getTicksExisted() < 40;
        }

        private boolean checkMovement() {
            if (data.getLastPosition() == Vector3d.ZERO) return false;

            Vector3d currentPos = player.getPositionVec();
            double distance = currentPos.distanceTo(data.getLastPosition());
            long timeDiff = System.currentTimeMillis() - data.getLastMoveTime();

            if (timeDiff > 0) {
                double speed = distance / (timeDiff / 1000.0);
                return speed > 25.0;
            }
            return false;
        }

        private boolean checkPing() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.player.connection == null) return false;

            NetworkPlayerInfo info = mc.player.connection.getPlayerInfo(player.getUniqueID());
            if (info != null) {
                int ping = info.getResponseTime();
                return ping > 1000 || ping < 0;
            }
            return false;
        }

        private boolean checkProfile() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.player.connection == null) return false;

            int count = 0;
            for (NetworkPlayerInfo networkInfo : mc.player.connection.getPlayerInfoMap()) {
                GameProfile profile = networkInfo.getGameProfile();
                if (player.getName().getString().equals(profile.getName())) {
                    count++;
                }
            }
            return count > 1;
        }
    }

    private void cleanup() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null) return;

        Iterator<UUID> iterator = playerDataMap.keySet().iterator();
        while (iterator.hasNext()) {
            UUID uuid = iterator.next();
            if (mc.world.getPlayerByUuid(uuid) == null) {
                removePlayerData(uuid);
                iterator.remove();
            }
        }
    }

    private void removePlayerData(UUID uuid) {
        playerDataMap.remove(uuid);
        suspectedPlayers.remove(uuid);
        confirmedBots.remove(uuid);
    }

    public static boolean isBot(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }

        UUID uuid = entity.getUniqueID();
        Minecraft mc = Minecraft.getInstance();

        if (mc.world == null || mc.player == null) {
            return false;
        }

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player.getUniqueID().equals(uuid)) {
                AntiBot module = getInstance();
                return module.confirmedBots.contains(uuid);
            }
        }
        return false;
    }

    public static boolean isBotU(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }

        PlayerEntity player = (PlayerEntity) entity;
        boolean invalidUUID = !player.getUniqueID().equals(PlayerEntity.getOfflineUUID(player.getName().getString()));

        if (invalidUUID) {
            return player.isInvisible();
        }

        return false;
    }

    private static AntiBot getInstance() {
        return Toffi.instance.manager.antiBot;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        playerDataMap.clear();
        suspectedPlayers.clear();
        confirmedBots.clear();
    }
}