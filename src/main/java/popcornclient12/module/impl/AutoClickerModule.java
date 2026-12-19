package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;
import popcornclient12.setting.BooleanSetting;
import net.minecraft.world.entity.player.Player;

/** Repeats vanilla attacks while the physical attack key is held, respecting attack cooldown. */
public final class AutoClickerModule extends Module {
    private final NumberSetting cps = addSetting(new NumberSetting("CPS", 8.0, 1.0, 20.0, 1.0));
    private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players only", false));
    private int ticksUntilClick;

    public AutoClickerModule() {
        super("AutoClicker", "Repeats attacks while holding left click, with a configurable rate.", Category.COMBAT);
    }

    @Override
    protected void onEnable() { ticksUntilClick = 0; }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.options == null || client.screen != null) return;
        if (!client.options.keyAttack.isDown()) {
            ticksUntilClick = 0;
            return;
        }
        if (ticksUntilClick > 0) {
            ticksUntilClick--;
            return;
        }
        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (target == client.player || !target.isAlive() || target.isSpectator()) return;
        if (playersOnly.get() && !(target instanceof Player)) return;
        if (client.player.getAttackStrengthScale(0.5F) < 1.0F) return;

        client.gameMode.attack(client.player, target);
        client.player.swing(InteractionHand.MAIN_HAND);
        ticksUntilClick = Math.max(1, Math.round(20.0F / cps.get().floatValue()) - 1);
    }
}
