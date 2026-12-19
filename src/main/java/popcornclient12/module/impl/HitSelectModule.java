package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;

/** Selects a nearby target inside a configurable view cone and attacks on cooldown. */
public final class HitSelectModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", 4.0, 2.0, 6.0, 0.5));
    private final NumberSetting angle = addSetting(new NumberSetting("FOV", 35.0, 5.0, 90.0, 5.0));
    private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players only", true));
    private final NumberSetting delay = addSetting(new NumberSetting("Attack delay (ticks)", 1, 1, 10, 1));
    private int wait;

    public HitSelectModule() {
        super("HitSelect", "Chooses the best nearby target inside your view cone when attacking.", Category.COMBAT);
    }

    @Override protected void onEnable() { wait = 0; }

    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.options == null
                || client.screen != null || !client.options.keyAttack.isDown()) return;
        if (wait > 0) { wait--; return; }
        if (client.player.getAttackStrengthScale(0.5F) < 1.0F) return;
        Vec3 look = client.player.getLookAngle().normalize();
        LivingEntity target = client.level.getEntitiesOfClass(LivingEntity.class,
                client.player.getBoundingBox().inflate(range.get()), e -> e != client.player && e.isAlive()
                        && !e.isSpectator() && (!playersOnly.get() || e instanceof Player)
                        && client.player.hasLineOfSight(e))
                .stream().filter(e -> {
                    Vec3 toward = e.getBoundingBox().getCenter().subtract(client.player.getEyePosition()).normalize();
                    double dot = Math.max(-1.0, Math.min(1.0, look.dot(toward)));
                    return Math.toDegrees(Math.acos(dot)) <= angle.get();
                }).min((a, b) -> Double.compare(client.player.distanceToSqr(a), client.player.distanceToSqr(b)))
                .orElse(null);
        if (target != null) {
            client.gameMode.attack(client.player, target);
            client.player.swing(InteractionHand.MAIN_HAND);
            wait = delay.get().intValue() - 1;
        }
    }
}
