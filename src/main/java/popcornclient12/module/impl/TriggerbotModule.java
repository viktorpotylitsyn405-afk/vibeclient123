package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;

/** Attacks the entity under the crosshair when the vanilla attack cooldown is ready. */
public final class TriggerbotModule extends Module {
    private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players only", false));
    private final NumberSetting delay = addSetting(new NumberSetting("Delay (ticks)", 1, 1, 10, 1));
    private int wait;

    public TriggerbotModule() {
        super("Triggerbot", "Automatically attacks a valid entity directly under your crosshair.", Category.COMBAT);
    }

    @Override protected void onEnable() { wait = 0; }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.screen != null
                || !(client.hitResult instanceof EntityHitResult hit)) return;
        if (wait > 0) { wait--; return; }

        Entity target = hit.getEntity();
        if (target == client.player || !target.isAlive() || target.isSpectator()) return;
        if (playersOnly.get() && !(target instanceof net.minecraft.world.entity.player.Player)) return;
        if (client.player.getAttackStrengthScale(0.5F) < 1.0F) return;

        client.gameMode.attack(client.player, target);
        client.player.swing(InteractionHand.MAIN_HAND);
        wait = delay.get().intValue() - 1;
    }
}
