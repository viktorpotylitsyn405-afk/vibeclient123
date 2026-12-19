package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import popcornclient12.module.Category;
import popcornclient12.module.Module;

/** Holds the vanilla forward key while enabled; stops cleanly when disabled. */
public final class AutoWalkModule extends Module {
    public AutoWalkModule() { super("AutoWalk", "Holds forward while no screen is open.", Category.MOVEMENT); }
    @Override protected void onTick(Minecraft client) {
        if (client.options != null && client.screen == null) client.options.keyUp.setDown(true);
    }
    @Override protected void onDisable() {
        Minecraft client = Minecraft.getInstance();
        if (client.options != null) client.options.keyUp.setDown(false);
    }
}
