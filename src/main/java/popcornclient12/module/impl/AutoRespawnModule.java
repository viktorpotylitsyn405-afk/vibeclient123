package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import net.minecraft.client.gui.screens.DeathScreen;

/** Requests the normal client respawn action after death. */
public final class AutoRespawnModule extends Module {
    public AutoRespawnModule() { super("AutoRespawn", "Automatically respawns after the death screen appears.", Category.PLAYER); }
    @Override protected void onTick(Minecraft client) {
        if (client.player != null && client.player.isDeadOrDying() && client.screen instanceof DeathScreen) {
            client.player.respawn();
            client.setScreen(null);
        }
    }
}
