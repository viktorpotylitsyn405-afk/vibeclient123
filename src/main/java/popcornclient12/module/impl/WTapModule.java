package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;

/** Briefly releases sprint after a valid hit to reproduce the classic W-tap reset. */
public final class WTapModule extends Module {
    private final NumberSetting pauseTicks = addSetting(new NumberSetting("Sprint pause", 2.0, 1.0, 5.0, 1.0));
    private int remaining;
    private float previousAttackStrength = 1.0F;
    public WTapModule() { super("WTap", "Temporarily releases sprint after connecting with a target.", Category.COMBAT); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.options == null || client.screen != null) return;
        float attackStrength = client.player.getAttackStrengthScale(0.5F);
        if (previousAttackStrength > 0.9F && attackStrength < 0.2F
                && client.hitResult instanceof EntityHitResult hit
                && hit.getEntity() != client.player && hit.getEntity().isAlive()) {
            remaining = pauseTicks.get().intValue();
        }
        previousAttackStrength = attackStrength;
        if (remaining > 0) {
            client.player.setSprinting(false);
            remaining--;
        }
    }
    @Override protected void onEnable() { remaining = 0; previousAttackStrength = 1.0F; }
    @Override protected void onDisable() { remaining = 0; previousAttackStrength = 1.0F; }
}
