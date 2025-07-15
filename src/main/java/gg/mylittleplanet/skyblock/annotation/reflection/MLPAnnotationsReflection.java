package gg.mylittleplanet.skyblock.annotation.reflection;

import com.google.gson.GsonBuilder;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import lombok.experimental.UtilityClass;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;

import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;

@UtilityClass
public class MLPAnnotationsReflection {

    public static @NotNull Set<@NotNull CommandAPICommand> registerCommands(@NotNull MLPSkyblock plugin, @NotNull String packageName) {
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

    public static void registerAllListeners(@NotNull MLPSkyblock plugin, @NotNull String packageName) {
        final Reflections reflections = new Reflections(packageName);
// Get classes with either MLPListener or MLPRemoteListener annotation
        final Set<Class<?>> listenerClasses = new HashSet<>();
        listenerClasses.addAll(reflections.getTypesAnnotatedWith(MLPListener.class));
        listenerClasses.addAll(reflections.getTypesAnnotatedWith(MLPRemoteListener.class));

        for (Class<?> clazz : listenerClasses) {
            try {
                Object instance = clazz.getDeclaredConstructor().newInstance();

                // Register as Bukkit listener if it implements Listener
                if (instance instanceof Listener listener)
                    plugin.registerListener(listener);

                // Register as remote event subscriber if it has the MLPRemoteListener annotation and implements EventSubscriber
                if (instance instanceof EventSubscriber<?> subscriber && clazz.isAnnotationPresent(MLPRemoteListener.class)) {
                    Class<?>[] eventTypes = clazz.getAnnotation(MLPRemoteListener.class).eventTypes();

                    for (Class<?> eventType : eventTypes) {
                        plugin.registerRemoteListener(eventType, subscriber);
                    }
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to register listener annotation: " + clazz.getName(), e);
            }
        }}

    public static void registerGsonAdapters(@NotNull MLPSkyblock plugin, @NotNull String packageName, @NotNull GsonBuilder builder) {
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