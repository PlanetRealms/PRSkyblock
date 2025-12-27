package gg.mylittleplanet.skyblock.annotation.reflection;

import com.google.gson.GsonBuilder;
import gg.mylittleplanet.commandapi.ExecutableCommand;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.*;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import lombok.experimental.UtilityClass;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;

import java.util.HashSet;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

@UtilityClass
public class MLPAnnotationsReflection {

    public static @NotNull Set<@NotNull ExecutableCommand<?, ?>> registerCommands(@NotNull MLPSkyblock plugin, @NotNull String packageName) {
        final Reflections reflections = new Reflections(packageName);
        final Set<Class<?>> commandClasses = reflections.getTypesAnnotatedWith(MLPCommand.class);
        final Set<ExecutableCommand<?, ?>> registeredCommands = new HashSet<>();

        for (Class<?> clazz : commandClasses) {
            try {
                ExecutableCommand<?, ?> command = (ExecutableCommand<?, ?>) clazz.getDeclaredConstructor().newInstance();
                if (command instanceof UsageCommandTree tree)
                    tree.load();

                command.register();
                registeredCommands.add(command);
            } catch (Exception e) {
               DEBUG_LOGGER.error(DebugSource.REFLECTION, "Failed to register command annotation: " + clazz.getName(), e);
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
                    Class<?> eventType = clazz.getAnnotation(MLPRemoteListener.class).value();
                    plugin.registerRemoteListener(eventType, subscriber);
                }
            } catch (Exception e) {
                DEBUG_LOGGER.error(DebugSource.REFLECTION, "Failed to register listener annotation: " + clazz.getName(), e);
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
                DEBUG_LOGGER.error(DebugSource.REFLECTION, "Failed to register gson adapter annotation: " + clazz.getName(), e);
            }
        }
    }

    public static void registerProxyEvents(@NotNull MLPSkyblock plugin, @NotNull String packageName) {
        final Reflections reflections = new Reflections(packageName);
        final Set<Class<?>> adapterClasses = reflections.getTypesAnnotatedWith(MLPProxyEvent.class);

        for (Class<?> clazz : adapterClasses) {
            try {
                MLPProxyEvent annotation = clazz.getAnnotation(MLPProxyEvent.class);
                final String eventId = annotation.value();

                plugin.registerEventConstructor(eventId, clazz);
            } catch (Exception e) {
                DEBUG_LOGGER.error(DebugSource.REFLECTION, "Failed to register proxy event annotation: " + clazz.getName(), e);
            }
        }
    }
}