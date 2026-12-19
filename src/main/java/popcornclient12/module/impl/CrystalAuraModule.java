package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;

/** Starter crystal PvP automation: breaks nearby crystals and places on obsidian/bedrock. */
public final class CrystalAuraModule extends Module {
    private final NumberSetting placeRange = addSetting(new NumberSetting("Place range", 4.0, 1.0, 6.0, 0.5));
    private final NumberSetting breakRange = addSetting(new NumberSetting("Break range", 5.0, 1.0, 6.0, 0.5));
    private final NumberSetting delay = addSetting(new NumberSetting("Action delay", 2.0, 0.0, 10.0, 1.0));
    private final BooleanSetting place = addSetting(new BooleanSetting("Place crystals", true));
    private final BooleanSetting breakCrystals = addSetting(new BooleanSetting("Break crystals", true));
    private int wait;

    public CrystalAuraModule() { super("CrystalAura", "Places and breaks end crystals around valid obsidian/bedrock bases.", Category.RAGECHEAT); }
    @Override protected void onEnable() { wait = 0; }

    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.screen != null) return;
        if (wait > 0) { wait--; return; }
        if (breakCrystals.get()) {
            EndCrystal crystal = client.level.getEntitiesOfClass(EndCrystal.class,
                    client.player.getBoundingBox().inflate(breakRange.get()), e -> e.isAlive())
                    .stream().min((a, b) -> Double.compare(client.player.distanceToSqr(a), client.player.distanceToSqr(b))).orElse(null);
            if (crystal != null) {
                client.gameMode.attack(client.player, crystal);
                client.player.swing(InteractionHand.MAIN_HAND);
                wait = delay.get().intValue();
                return;
            }
        }
        if (!place.get() || !client.player.getMainHandItem().is(Items.END_CRYSTAL)) return;
        BlockPos origin = client.player.blockPosition();
        BlockPos best = null;
        double bestDistance = placeRange.get() * placeRange.get();
        for (int x = -5; x <= 5; x++) for (int y = -2; y <= 2; y++) for (int z = -5; z <= 5; z++) {
            BlockPos pos = origin.offset(x, y, z);
            double distance = client.player.distanceToSqr(Vec3.atCenterOf(pos));
            if (distance > bestDistance) continue;
            if (!client.level.getBlockState(pos).is(Blocks.OBSIDIAN)
                    && !client.level.getBlockState(pos).is(Blocks.BEDROCK)) continue;
            if (!client.level.getBlockState(pos.above()).isAir() || !client.level.getBlockState(pos.above(2)).isAir()) continue;
            if (!client.level.getEntitiesOfClass(EndCrystal.class,
                    new net.minecraft.world.phys.AABB(pos.above()), e -> true).isEmpty()) continue;
            best = pos;
            bestDistance = distance;
        }
        if (best != null) {
            BlockHitResult hit = new BlockHitResult(new Vec3(best.getX() + 0.5, best.getY() + 1.0, best.getZ() + 0.5),
                    Direction.UP, best, false);
            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
            wait = delay.get().intValue();
        }
    }
}
