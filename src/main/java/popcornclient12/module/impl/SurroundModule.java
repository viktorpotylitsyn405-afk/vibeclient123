package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;

/** Places obsidian on the four horizontal sides of the player's feet. */
public final class SurroundModule extends Module {
    private final NumberSetting delay = addSetting(new NumberSetting("Place delay", 1.0, 0.0, 10.0, 1.0));
    private int wait;
    public SurroundModule() { super("Surround", "Builds a basic obsidian shell around your feet.", Category.RAGECHEAT); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.screen != null) return;
        if (wait > 0) { wait--; return; }
        int slot = findObsidian(client);
        if (slot < 0) return;
        BlockPos feet = client.player.blockPosition();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos target = feet.relative(direction);
            if (!client.level.getBlockState(target).canBeReplaced()) continue;
            BlockPos support = target.below();
            if (client.level.getBlockState(support).isAir()) continue;
            int oldSlot = client.player.getInventory().getSelectedSlot();
            client.player.getInventory().setSelectedSlot(slot);
            BlockHitResult hit = new BlockHitResult(new Vec3(support.getX() + 0.5, support.getY() + 1.0, support.getZ() + 0.5),
                    Direction.UP, support, false);
            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
            client.player.getInventory().setSelectedSlot(oldSlot);
            wait = delay.get().intValue();
            return;
        }
    }
    private int findObsidian(Minecraft client) {
        for (int i = 0; i < 9; i++) if (client.player.getInventory().getItem(i).is(Items.OBSIDIAN)) return i;
        return -1;
    }
}
