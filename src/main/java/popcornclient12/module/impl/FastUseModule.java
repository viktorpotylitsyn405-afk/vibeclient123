package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;

/** Repeats vanilla main-hand use while the use key is held. */
public final class FastUseModule extends Module {
    private final NumberSetting interval = addSetting(new NumberSetting("Interval (ticks)", 1, 1, 10, 1));
    private int wait;
    public FastUseModule() { super("FastUse", "Repeats the normal item-use action while right click is held.", Category.PLAYER); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.options == null || client.screen != null) return;
        if (!client.options.keyUse.isDown()) { wait = 0; return; }
        if (wait > 0) { wait--; return; }
        var result = client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        if (result.consumesAction()) client.player.swing(InteractionHand.MAIN_HAND);
        wait = interval.get().intValue() - 1;
    }
}
