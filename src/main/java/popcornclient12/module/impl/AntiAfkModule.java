package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;
import popcornclient12.setting.BooleanSetting;

/** Small periodic camera movement to avoid remaining perfectly idle. */
public final class AntiAfkModule extends Module {
    private final NumberSetting interval = addSetting(new NumberSetting("Turn interval (seconds)", 45, 10, 180, 5));
    private final BooleanSetting idleOnly = addSetting(new BooleanSetting("Only while idle", true));
    private int ticks;
    public AntiAfkModule() { super("AntiAFK", "Periodically turns the camera while you are idle.", Category.MISC); }
    @Override protected void onEnable() { ticks = 0; }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.screen != null) return;
        if (idleOnly.get() && (client.options.keyUp.isDown() || client.options.keyDown.isDown()
                || client.options.keyLeft.isDown() || client.options.keyRight.isDown()
                || client.options.keyAttack.isDown() || client.options.keyUse.isDown())) { ticks = 0; return; }
        if (++ticks >= interval.get().intValue() * 20) {
            client.player.setYRot(client.player.getYRot() + 12.0F);
            ticks = 0;
        }
    }
}
