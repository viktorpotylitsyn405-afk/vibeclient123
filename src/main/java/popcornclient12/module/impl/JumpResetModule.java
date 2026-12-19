package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;

/** Jumps on ground after taking damage to attempt a knockback reset. */
public final class JumpResetModule extends Module {
    private final BooleanSetting onlyWhileMoving = addSetting(new BooleanSetting("Only while moving", true));
    private int previousHurtTime;
    public JumpResetModule() { super("JumpReset", "Times a grounded jump after taking damage.", Category.COMBAT); }
    @Override protected void onEnable() { previousHurtTime = 0; }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.options == null || client.screen != null) return;
        int hurt = client.player.hurtTime;
        boolean moving = client.options.keyUp.isDown() || client.options.keyDown.isDown()
                || client.options.keyLeft.isDown() || client.options.keyRight.isDown();
        if (hurt > previousHurtTime && client.player.onGround() && (!onlyWhileMoving.get() || moving)) {
            client.player.jumpFromGround();
        }
        previousHurtTime = hurt;
    }
}
