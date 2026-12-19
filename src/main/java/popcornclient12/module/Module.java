package popcornclient12.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import popcornclient12.setting.Setting;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int keyCode;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <T extends Setting<?>> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public final void toggle() { setEnabled(!enabled); }
    public final void setEnabled(boolean value) {
        if (enabled == value) return;
        if (value) {
            onEnable();
            enabled = true;
        } else {
            enabled = false;
            onDisable();
        }
    }
    public final void tick(Minecraft client) {
        if (enabled) onTick(client);
    }

    protected void onEnable() {}
    protected void onDisable() {}
    protected void onTick(Minecraft client) {}

    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public boolean isEnabled() { return enabled; }
    public int keyCode() { return keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = Math.max(0, keyCode); }
    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
    public Setting<?> setting(String name) {
        return settings.stream().filter(s -> s.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }
}
