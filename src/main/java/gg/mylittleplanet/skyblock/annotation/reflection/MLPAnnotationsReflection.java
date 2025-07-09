package gg.mylittleplanet.skyblock.annotation.reflection;

import com.google.gson.GsonBuilder;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;

import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;

@UtilityClass
public class MLPAnnotationsReflection {

    public static @NotNull Set<@NotNull CommandAPICommand> registerCommands(@NotNull JavaPlugin plugin, @NotNull String packageName) {
        final Reflections reflections = new Reflections(packageName);
        final Set<Class<?>> commandClasses = reflections.getTypesAnnotatedWith(MLPCommand.class);
        final Set<CommandAPICommand> registeredCommands = new HashSet<>();

        for (Class<?> clazz : commandClasses) {
            try {
                CommandAPICommand command = (CommandAPICommand) clazz.getDeclaredConstructor().newInstance();
                command.register();
                registeredCommands.add(command);
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to register command annotation: " + clazz.getName(), e);
            }
        }
        return registeredCommands;
    }

    public static @NotNull Set<@NotNull Listener> registerListeners(@NotNull JavaPlugin plugin, @NotNull String packageName) {
        final Reflections reflections = new Reflections(packageName);
        final Set<Class<?>> listenerClasses = reflections.getTypesAnnotatedWith(MLPListener.class);
        final Set<Listener> registeredListeners = new HashSet<>();

        for (Class<?> clazz : listenerClasses) {
            try {
                Listener listener = (Listener) clazz.getDeclaredConstructor().newInstance();
                Bukkit.getPluginManager().registerEvents(listener, plugin);
                registeredListeners.add(listener);
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to register listener annotation: " + clazz.getName(), e);
            }
        }
        return registeredListeners;
    }

    public static void registerGsonAdapters(@NotNull JavaPlugin plugin, @NotNull String packageName, @NotNull GsonBuilder builder) {
        final Reflections reflections = new Reflections(packageName);
        final Set<Class<?>> adapterClasses = reflections.getTypesAnnotatedWith(MLPJsonAdapter.class);

        for (Class<?> clazz : adapterClasses) {
            try {
                MLPJsonAdapter annotation = clazz.getAnnotation(MLPJsonAdapter.class);
                final Object adapter = clazz.getDeclaredConstructor().newInstance();
                final boolean hierarchy = annotation.hierarchy();
                final Class<?> type = annotation.value();
                if (hierarchy)
                    builder.registerTypeHierarchyAdapter(type, adapter);
                else builder.registerTypeAdapter(type, adapter);
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to register gson adapter annotation: " + clazz.getName(), e);
            }
        }
    }
}