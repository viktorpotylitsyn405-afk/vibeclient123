package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;

/** Briefly flicks the view toward the entity under the crosshair, then restores it. */
public final class HitFlickModule extends Module {
    private final NumberSetting strength = addSetting(new NumberSetting("Flick strength", 100.0, 20.0, 100.0, 5.0));
    private float restoreYaw;
    private float restorePitch;
    private boolean restoreNextTick;

    public HitFlickModule() { super("HitFlick", "Performs a short view flick toward the current hit target.", Category.COMBAT); }

    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.options == null || client.screen != null) return;
        if (restoreNextTick) {
            client.player.setYRot(restoreYaw);
            client.player.setXRot(restorePitch);
            restoreNextTick = false;
            return;
        }
        if (!client.options.keyAttack.isDown() || !(client.hitResult instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (target == client.player || !target.isAlive()) return;
        restoreYaw = client.player.getYRot();
        restorePitch = client.player.getXRot();
        var delta = target.getEyePosition().subtract(client.player.getEyePosition());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        float amount = (float) (strength.get() / 100.0);
        client.player.setYRot(restoreYaw + Mth.wrapDegrees(yaw - restoreYaw) * amount);
        client.player.setXRot(Mth.clamp(restorePitch + (pitch - restorePitch) * amount, -90.0F, 90.0F));
        restoreNextTick = true;
    }
    @Override protected void onDisable() {
        Minecraft client = Minecraft.getInstance();
        if (restoreNextTick && client.player != null) {
            client.player.setYRot(restoreYaw);
            client.player.setXRot(restorePitch);
        }
        restoreNextTick = false;
    }
}
