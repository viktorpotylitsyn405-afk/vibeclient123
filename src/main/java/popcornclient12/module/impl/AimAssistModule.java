package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;
import popcornclient12.setting.BooleanSetting;
import net.minecraft.world.entity.player.Player;

/** Lightweight view-angle assistance while the attack input is held. */
public final class AimAssistModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", 4.0, 1.0, 6.0, 0.5));
    private final NumberSetting strength = addSetting(new NumberSetting("Strength", 35.0, 5.0, 100.0, 5.0));
    private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players only", false));
    private final BooleanSetting visibleOnly = addSetting(new BooleanSetting("Visible only", true));

    public AimAssistModule() {
        super("AimAssist", "Smoothly nudges your view toward a nearby living target while attacking.", Category.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.options == null
                || client.screen != null || !client.options.keyAttack.isDown()) return;

        LivingEntity target = client.level.getEntitiesOfClass(
                LivingEntity.class,
                client.player.getBoundingBox().inflate(range.get()),
                entity -> entity != client.player && entity.isAlive() && !entity.isSpectator()
                        && (!playersOnly.get() || entity instanceof Player)
                        && (!visibleOnly.get() || client.player.hasLineOfSight(entity))
        ).stream().min((a, b) -> Double.compare(
                client.player.distanceToSqr(a), client.player.distanceToSqr(b))).orElse(null);
        if (target == null) return;

        var difference = target.getEyePosition().subtract(client.player.getEyePosition());
        double horizontal = Math.sqrt(difference.x * difference.x + difference.z * difference.z);
        float targetYaw = (float) (Math.toDegrees(Math.atan2(difference.z, difference.x)) - 90.0);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(difference.y, horizontal));
        float factor = (float) (strength.get() / 100.0 * 0.35);

        client.player.setYRot(client.player.getYRot()
                + Mth.wrapDegrees(targetYaw - client.player.getYRot()) * factor);
        client.player.setXRot(Mth.clamp(
                client.player.getXRot() + (targetPitch - client.player.getXRot()) * factor,
                -90.0F, 90.0F));
    }
}
