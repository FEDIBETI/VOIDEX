package dev.voidex.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void register(Module module) {
        if (getModule(module.getName()).isPresent()) {
            throw new IllegalArgumentException("A module named '" + module.getName() + "' is already registered.");
        }
        modules.add(module);
    }

    public Optional<Module> getModule(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        return modules.stream()
                .filter(module -> module.getName().toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getModules(ModuleCategory category) {
        return modules.stream()
                .filter(module -> module.getCategory() == category)
                .toList();
    }
}
