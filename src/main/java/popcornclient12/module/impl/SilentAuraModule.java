package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;

/** Attacks the nearest valid entity without changing the visible camera rotation. */
public final class SilentAuraModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", 3.2, 1.0, 6.0, 0.1));
    private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players only", false));
    private final BooleanSetting visibleOnly = addSetting(new BooleanSetting("Visible only", true));
    private final NumberSetting delay = addSetting(new NumberSetting("Attack delay (ticks)", 10, 1, 20, 1));
    private int wait;

    public SilentAuraModule() {
        super("SilentAura", "Attacks the nearest valid target without visibly rotating your camera.", Category.COMBAT);
    }

    @Override protected void onEnable() { wait = 0; }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.screen != null) return;
        if (wait > 0) { wait--; return; }
        if (client.player.getAttackStrengthScale(0.5F) < 1.0F) return;

        LivingEntity target = null;
        double bestDistance = range.get();
        for (var entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || living == client.player
                    || !living.isAlive() || living.isSpectator()) continue;
            if (playersOnly.get() && !(living instanceof Player)) continue;
            double distance = client.player.distanceTo(living);
            if (distance > bestDistance || (visibleOnly.get() && !client.player.hasLineOfSight(living))) continue;
            bestDistance = distance;
            target = living;
        }

        if (target != null) {
            client.gameMode.attack(client.player, target);
            client.player.swing(InteractionHand.MAIN_HAND);
            wait = delay.get().intValue() - 1;
        }
    }
}
