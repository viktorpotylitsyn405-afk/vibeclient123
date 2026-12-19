package popcornclient12.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import popcornclient12.module.Module;
import popcornclient12.module.ModuleManager;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;
import popcornclient12.setting.Setting;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("popcornclient12.json");

    public void save(ModuleManager manager) {
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        JsonObject modules = new JsonObject();
        for (Module module : manager.all()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", module.isEnabled());
            entry.addProperty("keyCode", module.keyCode());
            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.settings()) {
                if (setting instanceof BooleanSetting bool) settings.addProperty(setting.name(), bool.get());
                else if (setting instanceof NumberSetting number) settings.addProperty(setting.name(), number.get());
            }
            entry.add("settings", settings);
            modules.add(module.name(), entry);
        }
        root.add("modules", modules);
        try {
            Files.createDirectories(file.getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(root));
            try {
                Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[Popcorn] Could not save config: " + exception.getMessage());
        }
    }

    public void load(ModuleManager manager) {
        if (!Files.isRegularFile(file)) return;
        try {
            JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);
            if (root == null || !root.has("modules")) return;
            JsonObject modules = root.getAsJsonObject("modules");
            for (Module module : manager.all()) {
                if (!modules.has(module.name())) continue;
                if (!modules.get(module.name()).isJsonObject()) continue;
                JsonObject entry = modules.getAsJsonObject(module.name());
                if (entry.has("keyCode") && entry.get("keyCode").isJsonPrimitive()
                        && entry.get("keyCode").getAsJsonPrimitive().isNumber()) module.setKeyCode(entry.get("keyCode").getAsInt());
                if (entry.has("settings") && entry.get("settings").isJsonObject()) {
                    JsonObject settings = entry.getAsJsonObject("settings");
                    for (Setting<?> setting : module.settings()) {
                        JsonElement value = settings.get(setting.name());
                        if (value == null || value.isJsonNull()) continue;
                        try {
                            if (setting instanceof BooleanSetting bool) bool.set(value.getAsBoolean());
                            else if (setting instanceof NumberSetting number) number.set(value.getAsDouble());
                        } catch (RuntimeException ignored) {
                            System.err.println("[Popcorn] Ignored invalid setting " + setting.name());
                        }
                    }
                }
                if (entry.has("enabled") && entry.get("enabled").isJsonPrimitive()
                        && entry.get("enabled").getAsJsonPrimitive().isBoolean()) {
                    module.setEnabled(entry.get("enabled").getAsBoolean());
                }
            }
        } catch (Exception exception) {
            System.err.println("[Popcorn] Could not load config: " + exception.getMessage());
        }
    }

    public Path file() { return file; }
}
