package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;

/** Repeats the vanilla use-item action while the physical use key is held. */
public final class RightClickerModule extends Module {
    private final NumberSetting cps = addSetting(new NumberSetting("CPS", 8.0, 1.0, 20.0, 1.0));
    private final BooleanSetting mainHandOnly = addSetting(new BooleanSetting("Main hand only", true));
    private int ticksUntilUse;

    public RightClickerModule() {
        super("RightClicker", "Repeats vanilla item use while right click is held.", Category.COMBAT);
    }

    @Override protected void onEnable() { ticksUntilUse = 0; }

    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.options == null || client.screen != null) return;
        if (!client.options.keyUse.isDown()) { ticksUntilUse = 0; return; }
        if (ticksUntilUse > 0) { ticksUntilUse--; return; }

        InteractionHand hand = InteractionHand.MAIN_HAND;
        var result = client.gameMode.useItem(client.player, hand);
        if (result.consumesAction()) client.player.swing(hand);
        if (!mainHandOnly.get()) {
            var offhand = client.gameMode.useItem(client.player, InteractionHand.OFF_HAND);
            if (offhand.consumesAction()) client.player.swing(InteractionHand.OFF_HAND);
        }
        ticksUntilUse = Math.max(1, Math.round(20.0F / cps.get().floatValue()) - 1);
    }
}
