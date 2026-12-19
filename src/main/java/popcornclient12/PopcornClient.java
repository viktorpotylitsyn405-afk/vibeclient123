package popcornclient12;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import popcornclient12.gui.ClickGuiScreen;
import popcornclient12.module.ModuleManager;

public final class PopcornClient implements ClientModInitializer {
    public static final String NAME = "Popcorn Client";
    public static final ModuleManager MODULES = new ModuleManager();
    private static KeyMapping clickGuiKey;

    @Override
    public void onInitializeClient() {
        MODULES.initialize();
        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.popcornclient12.click_gui",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MODULES.tick(client);
            while (clickGuiKey.consumeClick()) {
                if (client.screen instanceof ClickGuiScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });
    }

    public static void notify(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("[Popcorn] " + message), true);
        }
    }
}
