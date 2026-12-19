package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;

/** Fills nearby one-block floor-level holes with obsidian from the hotbar. */
public final class HoleFillModule extends Module {
    private final NumberSetting radius = addSetting(new NumberSetting("Radius", 3.0, 1.0, 5.0, 1.0));
    private final NumberSetting delay = addSetting(new NumberSetting("Place delay", 2.0, 0.0, 10.0, 1.0));
    private int wait;
    public HoleFillModule() { super("HoleFill", "Fills nearby floor-level air holes with hotbar obsidian.", Category.RAGECHEAT); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.screen != null) return;
        if (wait > 0) { wait--; return; }
        int slot = -1;
        for (int i = 0; i < 9; i++) if (client.player.getInventory().getItem(i).is(Items.OBSIDIAN)) { slot = i; break; }
        if (slot < 0) return;
        BlockPos center = client.player.blockPosition();
        int r = radius.get().intValue();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            if (x * x + z * z > r * r || (x == 0 && z == 0)) continue;
            BlockPos target = center.offset(x, 0, z);
            if (!client.level.getBlockState(target).canBeReplaced()
                    || !client.level.getBlockState(target.above()).canBeReplaced()
                    || client.level.getBlockState(target.below()).isAir()) continue;
            boolean enclosed = true;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (client.level.getBlockState(target.relative(direction)).canBeReplaced()) {
                    enclosed = false;
                    break;
                }
            }
            if (!enclosed) continue;
            int oldSlot = client.player.getInventory().getSelectedSlot();
            client.player.getInventory().setSelectedSlot(slot);
            BlockPos support = target.below();
            BlockHitResult hit = new BlockHitResult(new Vec3(support.getX() + 0.5, support.getY() + 1.0, support.getZ() + 0.5),
                    Direction.UP, support, false);
            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
            client.player.getInventory().setSelectedSlot(oldSlot);
            wait = delay.get().intValue();
            return;
        }
    }
}
