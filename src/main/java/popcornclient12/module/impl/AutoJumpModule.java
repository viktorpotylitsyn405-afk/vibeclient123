package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;

/** Automatically jumps while the player is moving on the ground. */
public final class AutoJumpModule extends Module {
    private final BooleanSetting forwardOnly = addSetting(new BooleanSetting("Forward only", true));
    private final NumberSetting interval = addSetting(new NumberSetting("Interval (ticks)", 1, 1, 10, 1));
    private int wait;
    public AutoJumpModule() { super("AutoJump", "Jumps automatically while moving on the ground.", Category.MOVEMENT); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.options == null || client.screen != null) return;
        boolean moving = forwardOnly.get() ? client.options.keyUp.isDown()
                : client.options.keyUp.isDown() || client.options.keyDown.isDown()
                || client.options.keyLeft.isDown() || client.options.keyRight.isDown();
        if (!moving) { wait = 0; return; }
        if (wait > 0) { wait--; return; }
        if (client.player.onGround()) {
            Vec3 v = client.player.getDeltaMovement();
            client.player.setDeltaMovement(v.x, 0.42, v.z);
            wait = interval.get().intValue() - 1;
        }
    }
}
