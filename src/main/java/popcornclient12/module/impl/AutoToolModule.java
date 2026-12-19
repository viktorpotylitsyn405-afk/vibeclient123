package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;

/** Selects the strongest mining tool in the hotbar while the player is breaking a block. */
public final class AutoToolModule extends Module {
    private final BooleanSetting onlyWhileAttacking = addSetting(
            new BooleanSetting("Only while mining", true));
    private final BooleanSetting restoreSlot = addSetting(new BooleanSetting("Restore previous slot", false));
    private int originalSlot = -1;
    private boolean wasMining;

    public AutoToolModule() {
        super("AutoTool", "Selects the best hotbar tool for the targeted block.", Category.PLAYER);
    }

    @Override protected void onDisable() {
        Minecraft client = Minecraft.getInstance();
        if (restoreSlot.get() && client.player != null && wasMining && originalSlot >= 0) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
        originalSlot = -1; wasMining = false;
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.options == null || client.screen != null) return;
        boolean mining = client.options.keyAttack.isDown();
        if (onlyWhileAttacking.get() && !mining) {
            if (wasMining && restoreSlot.get() && originalSlot >= 0) client.player.getInventory().setSelectedSlot(originalSlot);
            wasMining = false; originalSlot = -1; return;
        }
        if (mining && !wasMining) originalSlot = client.player.getInventory().getSelectedSlot();
        wasMining = mining;
        if (!(client.hitResult instanceof BlockHitResult hit)) return;

        var state = client.level.getBlockState(hit.getBlockPos());
        int bestSlot = client.player.getInventory().getSelectedSlot();
        float bestSpeed = client.player.getInventory().getItem(bestSlot).getDestroySpeed(state);

        for (int slot = 0; slot < 9; slot++) {
            float speed = client.player.getInventory().getItem(slot).getDestroySpeed(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }
        client.player.getInventory().setSelectedSlot(bestSlot);
    }
}
