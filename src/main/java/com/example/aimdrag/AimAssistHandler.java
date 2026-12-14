package com.example.aimdrag;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class AimAssistHandler {
    private boolean enabled = false;
    private double range = 4.5D;
    private double sensitivityMultiplier = 0.35D;

    private boolean applyingSlowdown = false;
    private float originalSensitivity = 0.5F;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) {
            return;
        }

        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            // Do not fight the player's mouse-sensitivity slider while a GUI is open.
            restoreSensitivity(mc);
            return;
        }

        boolean shouldSlow = enabled && isAimingAtPlayer(mc);
        if (shouldSlow) {
            if (!applyingSlowdown) {
                originalSensitivity = mc.gameSettings.mouseSensitivity;
                applyingSlowdown = true;
            }

            // Use the saved baseline every tick; never multiply an already reduced value.
            mc.gameSettings.mouseSensitivity = clampSensitivity(
                    originalSensitivity * (float) sensitivityMultiplier
            );
        } else {
            restoreSensitivity(mc);
        }
    }

    private boolean isAimingAtPlayer(Minecraft mc) {
        Vec3 start = mc.thePlayer.getPositionEyes(1.0F);
        Vec3 look = mc.thePlayer.getLook(1.0F);
        Vec3 end = start.addVector(
                look.xCoord * range,
                look.yCoord * range,
                look.zCoord * range
        );

        // If a solid block is closer than the player's hitbox, do not activate through the wall.
        MovingObjectPosition blockHit = mc.theWorld.rayTraceBlocks(
                start, end, false, true, false
        );
        double nearestAllowedDistance = range;
        if (blockHit != null && blockHit.hitVec != null) {
            nearestAllowedDistance = Math.min(
                    range, start.distanceTo(blockHit.hitVec)
            );
        }

        for (Object object : mc.theWorld.loadedEntityList) {
            if (!(object instanceof EntityPlayer)) {
                continue;
            }

            EntityPlayer target = (EntityPlayer) object;
            if (target == mc.thePlayer || target.isDead || !target.isEntityAlive()) {
                continue;
            }

            // Slightly expand the hitbox to make edge-of-model aiming less brittle.
            AxisAlignedBB box = target.getEntityBoundingBox().expand(0.12D, 0.12D, 0.12D);
            MovingObjectPosition hit = box.calculateIntercept(start, end);
            if (hit == null || hit.hitVec == null) {
                continue;
            }

            double hitDistance = start.distanceTo(hit.hitVec);
            if (hitDistance <= nearestAllowedDistance + 1.0E-4D) {
                return true;
            }
        }

        return false;
    }

    private void restoreSensitivity(Minecraft mc) {
        if (applyingSlowdown) {
            mc.gameSettings.mouseSensitivity = originalSensitivity;
            applyingSlowdown = false;
        }
    }

    private float clampSensitivity(float value) {
        // Vanilla's sensitivity option normally ranges from 0 to 1.
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            restoreSensitivity(Minecraft.getMinecraft());
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public double getRange() {
        return range;
    }

    public boolean setRange(double range) {
        if (Double.isNaN(range) || Double.isInfinite(range) || range < 1.0D || range > 32.0D) {
            return false;
        }
        this.range = range;
        return true;
    }

    public double getSensitivityMultiplier() {
        return sensitivityMultiplier;
    }

    public boolean setSensitivityMultiplier(double multiplier) {
        if (Double.isNaN(multiplier) || Double.isInfinite(multiplier)
                || multiplier < 0.05D || multiplier > 1.0D) {
            return false;
        }
        this.sensitivityMultiplier = multiplier;
        return true;
    }
}
