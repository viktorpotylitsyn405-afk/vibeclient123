package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import net.minecraft.world.phys.EntityHitResult;

/** Uses an equipped offhand shield during close-range attacks to provide a block-hit rhythm. */
public final class BlockHitModule extends Module {
    private final BooleanSetting requireTarget = addSetting(new BooleanSetting("Require target", true));
    private int useTicks;
    public BlockHitModule() { super("BlockHit", "Briefly raises an offhand shield between close-range attacks.", Category.COMBAT); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.options == null || client.screen != null) return;
        if (useTicks > 0) { useTicks--; return; }
        if (!client.options.keyAttack.isDown() || !client.player.getOffhandItem().is(Items.SHIELD)) return;
        if (requireTarget.get() && (!(client.hitResult instanceof EntityHitResult hit) || hit.getEntity() == client.player)) return;
        client.gameMode.useItem(client.player, InteractionHand.OFF_HAND);
        useTicks = 3;
    }
}
