package toffi.free.module.impl.combat;

import com.google.common.eventbus.Subscribe;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.network.play.client.CEntityActionPacket;
import net.minecraft.network.play.client.CPlayerDiggingPacket;
import net.minecraft.network.play.client.CPlayerPacket;
import net.minecraft.potion.Effects;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.datafix.fixes.VillagerLevelAndXpFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector2f;
import net.minecraft.util.math.vector.Vector3d;
import toffi.free.Toffi;
import toffi.free.event.EventUpdate;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;
import toffi.free.module.settings.BooleanOption;
import toffi.free.module.settings.SliderOption;
import toffi.free.util.aura.*;
import toffi.free.util.math.SensitivityUtil;
import toffi.free.util.time.StopWatch;


import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static java.lang.Math.hypot;
import static net.minecraft.util.math.MathHelper.clamp;
import static net.minecraft.util.math.MathHelper.wrapDegrees;

/**
 * Create by Weximus
 *
 * @since 29.12.2025
 */

public class KillAura extends Module {

    public final SliderOption attackRange = new SliderOption("Дистанция аттаки", 3f, 3f, 6f, 0.1f);

    public final BooleanOption onlyCrit = new BooleanOption("Только криты", true);

    private LivingEntity target;
    final StopWatch cooldownTimer = new StopWatch();

    public KillAura() {
        super("KillAura", Category.COMBAT);
        add(attackRange, onlyCrit);
    }

    @Subscribe
    public void onUpdate(EventUpdate e) {

        if (mc.player == null || mc.world == null) return;

        checkFocus();

        if (target != null) {
            defaultAttack();
        } else {
            reset();
        }
    }

    private void defaultAttack() {
        if (!Toffi.instance.manager.autoPotion.isActive()) {
            updateRotation(80, 35);
        }

        checkAttackAndAttack();
    }

    private void checkAttackAndAttack() {
        if (shouldAttack(target, false, onlyCrit.get(), -50L)) {
            this.updateAttack();

            cooldownTimer.reset();
        }
    }

    private void checkFocus() {
        if (!isValid(target)) {
            updateTarget();
        }
    }

    private void updateTarget() {
        List<LivingEntity> targets = new ArrayList<>();

        if (mc.player == null || mc.world == null) return;

        for (Entity entity : mc.world.getAllEntities()) {
            if (entity instanceof LivingEntity living && isValid(living)) {
                targets.add(living);
            }
        }

        if (targets.isEmpty()) {
            target = null;
            return;
        }

        if (targets.size() == 1) {
            target = targets.get(0);
            return;
        }

        if (targets.size() > 1) {
            targets.sort(Comparator.comparingDouble(this::getDistance).thenComparingDouble(this::getEntityHealth));
        }

        target = targets.get(0);
    }

    private void updateRotation(float rotationYawSpeed, float rotationPitchSpeed) {
        Vector3d bestHitbox = getVector(target);

        if (bestHitbox == null) {
            bestHitbox = target.getEyePosition(1);
        }

        double x = bestHitbox.x - mc.player.getPosX();
        double y = bestHitbox.y - mc.player.getEyePosition(1).y;
        double z = bestHitbox.z - mc.player.getPosZ();

        float yawToTarget = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - 90);
        float pitchToTarget = (float) (-Math.toDegrees(Math.atan2(y, hypot(x, z))));

        float yawDelta = (wrapDegrees(yawToTarget - mc.player.rotationYaw));
        float pitchDelta = (wrapDegrees(pitchToTarget - mc.player.rotationPitch));

        float clampedYaw = Math.min(Math.max(Math.abs(yawDelta), 1.0f), rotationYawSpeed);
        float clampedPitch = Math.min(Math.max(Math.abs(pitchDelta), 1.0f), rotationPitchSpeed);

        float yaw = mc.player.rotationYaw + (yawDelta > 0 ? clampedYaw : -clampedYaw);
        float pitch = clamp(mc.player.rotationPitch + (pitchDelta > 0 ? clampedPitch : -clampedPitch), -89.0F, 89.0F);

        float gcd = SensitivityUtil.getSensValue();
        yaw -= (yaw - mc.player.rotationYaw) % gcd;
        pitch -= (pitch - mc.player.rotationPitch) % gcd;

        RotationService.update(new Rotation(yaw, pitch), 360, 360, 4, 5);
    }

    private void updateAttack() {

        mc.player.setSprinting(false);
        mc.player.connection.sendPacket(new CEntityActionPacket(mc.player, CEntityActionPacket.Action.STOP_SPRINTING));

        if ((mc.player.isInWater() || getBlock(0, -0.2f, 0) == Blocks.WATER) && getBlock(0, 1, 0) == Blocks.AIR && mc.gameSettings.keyBindJump.isKeyDown()) {
            if (mc.player.fallDistance == 0.0f) {
                return;
            }
        }

        if (mc.player.isBlocking()) {
            mc.playerController.onStoppedUsingItem(mc.player);
        }

        if (target.getActiveItemStack().getItem().getUseAction(target.getActiveItemStack()) == UseAction.BLOCK) {
            breakShield(target);
        } else {
            mc.playerController.attackEntity(mc.player, target);
            mc.player.swingArm(Hand.MAIN_HAND);
        }

        mc.player.setSprinting(true);
        mc.player.connection.sendPacket(new CEntityActionPacket(mc.player, CEntityActionPacket.Action.START_SPRINTING));
    }

    private void breakShield(LivingEntity target) {
        if (target instanceof PlayerEntity) {
            PlayerEntity playerTarget = (PlayerEntity) target;
            if (playerTarget.isActiveItemStackBlocking()) {
                ItemStack activeItem = playerTarget.getActiveItemStack();
                if (activeItem.getItem().getUseAction(activeItem) == UseAction.BLOCK) {
                    int axeSlot = -1;
                    ItemStack mainHand = mc.player.getHeldItemMainhand();

                    if (mainHand.getItem() instanceof AxeItem) {
                        axeSlot = mc.player.inventory.currentItem;
                    } else {
                        for (int i = 0; i < 9; i++) {
                            ItemStack stack = mc.player.inventory.getStackInSlot(i);
                            if (stack.getItem() instanceof AxeItem) {
                                axeSlot = i;
                                break;
                            }
                        }
                    }

                    if (axeSlot != -1 && axeSlot != mc.player.inventory.currentItem) {
                        mc.player.inventory.currentItem = axeSlot;
                        mc.player.connection.sendPacket(new CPlayerPacket.RotationPacket(
                                mc.player.rotationYaw,
                                mc.player.rotationPitch,
                                mc.player.isOnGround()
                        ));
                    }

                    if (mc.player.getCooledAttackStrength(0.5f) >= 0.9f) {
                        for (int i = 0; i < 2; i++) {
                            mc.playerController.attackEntity(mc.player, target);
                            mc.player.swingArm(Hand.MAIN_HAND);
                        }
                    }
                }
            }
        }
    }

    private boolean isValid(LivingEntity entity) {
        if (entity == null) return false;

        float dst = attackRange.getValue().floatValue();

        if (getDistance(entity) > dst) return false;

        if (entity instanceof PlayerEntity && (Toffi.instance.manager.antiBot.enable && AntiBot.isBot(entity))) return false;
        if (entity instanceof FakePlayer) return false;
        if (entity.getHealth() <= 0 || !entity.isAlive() || entity.equals(mc.player)) return false;
        if (entity instanceof ArmorStandEntity) return false;
        if (entity instanceof VillagerEntity) return true;

        if (entity instanceof AnimalEntity) return false;
        if (entity instanceof MobEntity) return false;

        return entity.isAlive();
    }

    private double getEntityArmor(PlayerEntity entityPlayer2) {
        double d2 = 0.0;
        for (int i2 = 0; i2 < 4; ++i2) {
            ItemStack is = entityPlayer2.inventory.armorInventory.get(i2);
            if (!(is.getItem() instanceof ArmorItem)) continue;
            d2 += getProtectionLvl(is);
        }
        return d2;
    }

    private double getProtectionLvl(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem i) {
            double damageReduceAmount = i.getDamageReduceAmount();
            if (stack.isEnchanted()) {
                damageReduceAmount += (double) EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, stack) * 0.25;
            }
            return damageReduceAmount;
        }
        return 0;
    }

    private double getEntityHealth(LivingEntity ent) {
        if (ent instanceof PlayerEntity player) {
            return (double) (player.getHealth() + player.getAbsorptionAmount()) * (getEntityArmor(player) / 20.0);
        }
        return ent.getHealth() + ent.getAbsorptionAmount();
    }

    public Vector3d getVector(Entity target) {
        if (target.getDistance(target) >= 36) {
            return null;
        } else {
            return target.getPositionVec().add(0, target.getEyeHeight(), 0);
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        target = null;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        reset();
    }

    private void reset() {
        target = null;
        RotationService.update(new Rotation(FreerotationHelper.freeYaw, FreerotationHelper.freePitch), 25, 25, 0, 5);
    }

    private Vector3d getVector3d(LivingEntity me, LivingEntity to) {

        double wHalf = to.getWidth() / 2;

        float dst = attackRange.getValue().floatValue();

        double yExpand = clamp(me.getPosYEye() - to.getPosY(), 0, to.getHeight() * (mc.player.getDistance(to) / (dst)));

        double xExpand = clamp(mc.player.getPosX() - to.getPosX(), -wHalf, wHalf);
        double zExpand = clamp(mc.player.getPosZ() - to.getPosZ(), -wHalf, wHalf);

        return new Vector3d(
                to.getPosX() - me.getPosX() + xExpand,
                to.getPosY() - me.getPosYEye() + yExpand,
                to.getPosZ() - me.getPosZ() + zExpand
        );
    }

    private boolean isBestMomentToHit(boolean onCrit) {
        if (!onCrit) return true;

        float adaptiveFallValue = 0.0f, maxFallOff = 0.2f;
        if (getYCapacityOnPlayerPos(2) > .20000004768371582D) {
            adaptiveFallValue = maxFallOff;
        }

        final boolean hasFall = convenientFallOffset() > adaptiveFallValue || getYCapacityOnPlayerPos(2) < 0.1f;

        if (hasFall) return true;

        final boolean badLiquidMoment = !mc.player.movementInput.jump && (mc.player.isInWater() || mc.player.isInLava())
                || mc.player.areEyesInFluid(FluidTags.WATER) || mc.player.areEyesInFluid(FluidTags.LAVA) || mc.player.isMaterialInBB(Material.WEB);

        final boolean skipFallCheck =
                badLiquidMoment ||
                        (!mc.player.movementInput.jump && mc.player.ticksOnGround > 6) &&
                        mc.player.isOnLadder() ||
                        mc.player.isElytraFlying() ||
                        mc.player.isRidingHorse() ||
                        mc.player.isPotionActive(Effects.BLINDNESS) || mc.player.isPotionActive(Effects.LEVITATION) || mc.player.isPotionActive(Effects.SLOW_FALLING) ||
                        mc.player.abilities.isFlying ||
                        mc.player.getPosY() < -64.D;

        return skipFallCheck;
    }

    private double convenientFallOffset() {
        double fallOffset = mc.player.fallDistance;
        if (mc.world != null && !mc.player.isOnGround() && mc.player.getMotion().y < -.0784000015258789D && !mc.world.getBlockState(mc.player.getPosition()).getMaterial().isLiquid()
                && !mc.world.getBlockState(mc.player.getPosition().up()).getMaterial().isLiquid()) {
            if (mc.player.fallDistance < -mc.player.getMotion().y && mc.player.ticksOnGround > 6) fallOffset = -mc.player.getMotion().y;
        }
        return fallOffset;
    }

    private double getYCapacityOnPlayerPos(int rangeY) {
        if (mc.world == null) return 1.D;
        Vector3d eyePos = mc.player.getEyePosition(mc.getRenderPartialTicks());
        double minDst = rangeY * 2.D, dst;
        double maxY = 255, minY = -64;
        final float selfWD2 = mc.player.getWidth() / 2.F - 1E-2F;
        RayTraceResult first, second;
        for (final Vector3d vec : Arrays.asList(eyePos.add(-selfWD2, .0D, -selfWD2), eyePos.add(selfWD2, .0D, selfWD2), eyePos.add(selfWD2, .0D, -selfWD2), eyePos.add(-selfWD2, .0D, selfWD2))) {
            first = mc.world.rayTraceBlocks(new RayTraceContext(vec, vec.add(0.D, -rangeY, 0.D), RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.ANY, mc.player));
            second = mc.world.rayTraceBlocks(new RayTraceContext(vec, vec.add(0.D, rangeY, 0.D), RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.ANY, mc.player));
            if (maxY > second.getHitVec().y) maxY = second.getHitVec().y;
            if (minY < first.getHitVec().y) minY = first.getHitVec().y;
            dst = maxY - minY;
            if (minDst > dst) minDst = dst;
        }
        return minDst - mc.player.getHeight();
    }

    private boolean cancelSprintTick() {
        if (target != null && shouldAttack(target, false, onlyCrit.get(), -50L)) {
            if (!mc.player.isOnGround() && !mc.player.areEyesInFluid(FluidTags.WATER)) {
                return mc.player.getMotion().y <= .0030162615090425808;
            }
        }
        return false;
    }

    public static long getMsCooldown() {
        long msCooldown;

        double attributeAttackSpeed = mc.player.getAttributeValue(Attributes.ATTACK_SPEED);
        float maxDeviation = .2F;
        msCooldown = (long) ((1.F / attributeAttackSpeed) * 1000.F * (1.F - Math.min(maxDeviation, 1.F)));
        //low hand
        if (attributeAttackSpeed == 4.D || attributeAttackSpeed == 4.4000000059604645 || attributeAttackSpeed == 4.800000011920929)
            msCooldown = 450L;
        msCooldown = Math.max(msCooldown, 450L);

        return msCooldown;
    }

    public boolean msCooldownReached(long msOffset) {
        return cooldownTimer.isReached(getMsCooldown() + msOffset);
    }

    public boolean shouldAttack(LivingEntity livingTarget, boolean distanceCheck, boolean onlyCrit, long cooldownMSOffset) {
        //dst
        if (distanceCheck && livingTarget != null)
            return false;

        //cooldown
        if (!msCooldownReached(cooldownMSOffset)) return false;

        return isBestMomentToHit(onlyCrit);
    }

    private double getDistance(LivingEntity entity) {
        return getVector3d(mc.player, entity).length();
    }

    public static Block getBlock(double x, double y, double z) {
        return mc.player == null && mc.world == null ? Blocks.AIR : mc.world.getBlockState(mc.player.getPosition().add(x, y, z)).getBlock();
    }
}