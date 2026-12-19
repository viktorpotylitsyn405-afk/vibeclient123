package popcornclient12.module.impl;

import net.minecraft.client.Minecraft;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.NumberSetting;

public final class FullbrightModule extends Module {
    private final NumberSetting gamma = addSetting(new NumberSetting("Gamma", 16.0, 1.0, 16.0, 1.0));
    private double previousGamma = 1.0;

    public FullbrightModule() {
        super("Fullbright", "Raises client gamma while enabled.", Category.RENDER);
    }

    @Override protected void onEnable() {
        Minecraft client = Minecraft.getInstance();
        if (client.options == null) return;
        previousGamma = client.options.gamma().get();
        apply();
    }

    @Override protected void onTick(Minecraft client) { apply(); }

    private void apply() {
        Minecraft client = Minecraft.getInstance();
        if (client.options != null) client.options.gamma().set(gamma.get());
    }

    @Override protected void onDisable() {
        Minecraft client = Minecraft.getInstance();
        if (client.options != null) client.options.gamma().set(previousGamma);
    }
}
