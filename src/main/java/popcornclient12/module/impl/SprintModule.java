package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;

public final class SprintModule extends Module {
    private final BooleanSetting forwardOnly = addSetting(new BooleanSetting("Forward only", true));
    private final BooleanSetting stopWhileSneaking = addSetting(new BooleanSetting("Stop while sneaking", true));

    public SprintModule() {
        super("Sprint", "Automatically sprint while moving.", Category.MOVEMENT);
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.options == null) return;
        boolean moving = forwardOnly.get() ? client.options.keyUp.isDown()
                : client.options.keyUp.isDown() || client.options.keyLeft.isDown()
                || client.options.keyRight.isDown() || client.options.keyDown.isDown();
        if (stopWhileSneaking.get() && client.player.isCrouching()) {
            client.player.setSprinting(false);
            return;
        }
        client.player.setSprinting(moving);
    }
}
