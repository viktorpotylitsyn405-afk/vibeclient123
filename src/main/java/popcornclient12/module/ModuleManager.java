package popcornclient12.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import popcornclient12.config.ConfigManager;
import popcornclient12.module.impl.FullbrightModule;
import popcornclient12.module.impl.AutoToolModule;
import popcornclient12.module.impl.AimAssistModule;
import popcornclient12.module.impl.TriggerbotModule;
import popcornclient12.module.impl.AutoClickerModule;
import popcornclient12.module.impl.SprintModule;
import popcornclient12.module.impl.RightClickerModule;
import popcornclient12.module.impl.HoleFillModule;
import popcornclient12.module.impl.SurroundModule;
import popcornclient12.module.impl.CrystalAuraModule;
import popcornclient12.module.impl.WTapModule;
import popcornclient12.module.impl.JumpResetModule;
import popcornclient12.module.impl.HitSelectModule;
import popcornclient12.module.impl.HitFlickModule;
import popcornclient12.module.impl.BlockHitModule;
import popcornclient12.module.impl.SilentAuraModule;
import popcornclient12.module.impl.AutoJumpModule;
import popcornclient12.module.impl.AutoWalkModule;
import popcornclient12.module.impl.AntiAfkModule;
import popcornclient12.module.impl.AutoRespawnModule;
import popcornclient12.module.impl.FastUseModule;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final Set<Integer> previouslyDown = new HashSet<>();
    private final ConfigManager config = new ConfigManager();

    public void initialize() {
        if (!modules.isEmpty()) return;
        register(new SprintModule());
        register(new FullbrightModule());
        register(new AimAssistModule());
        register(new AutoClickerModule());
        register(new TriggerbotModule());
        register(new AutoToolModule());
        register(new RightClickerModule());
        register(new BlockHitModule());
        register(new SilentAuraModule());
        register(new HitFlickModule());
        register(new HitSelectModule());
        register(new JumpResetModule());
        register(new WTapModule());
        register(new CrystalAuraModule());
        register(new SurroundModule());
        register(new HoleFillModule());
        register(new AutoJumpModule());
        register(new AutoWalkModule());
        register(new AntiAfkModule());
        register(new AutoRespawnModule());
        register(new FastUseModule());
        config.load(this);
    }

    public void register(Module module) { modules.add(module); }

    public void tick(Minecraft client) {
        for (Module module : modules) {
            try { module.tick(client); }
            catch (RuntimeException exception) {
                module.setEnabled(false);
                System.err.println("[Popcorn] Disabled " + module.name() + " after an error: " + exception.getMessage());
            }
        }
        if (client.getWindow() == null) return;
        long handle = client.getWindow().handle();
        Set<Integer> downNow = new HashSet<>();
        for (Module module : modules) {
            int key = module.keyCode();
            if (key > 0 && GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS) downNow.add(key);
        }
        if (client.screen == null) {
            for (int key : downNow) {
                if (!previouslyDown.contains(key)) {
                    modules.stream().filter(module -> module.keyCode() == key).findFirst().ifPresent(Module::toggle);
                    save();
                }
            }
        }
        previouslyDown.clear();
        previouslyDown.addAll(downNow);
    }

    public void bind(Module target, int keyCode) {
        int normalized = Math.max(0, keyCode);
        if (normalized != 0) {
            for (Module module : modules) {
                if (module != target && module.keyCode() == normalized) module.setKeyCode(0);
            }
        }
        target.setKeyCode(normalized);
        if (normalized != 0) previouslyDown.add(normalized);
    }

    public void save() { config.save(this); }
    public List<Module> all() { return Collections.unmodifiableList(modules); }
    public List<Module> in(Category category) {
        return modules.stream().filter(m -> m.category() == category).toList();
    }
    public Module find(String name) {
        return modules.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }
}
