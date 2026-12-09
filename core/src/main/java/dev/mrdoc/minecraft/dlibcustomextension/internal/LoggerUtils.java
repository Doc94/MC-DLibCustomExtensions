package dev.mrdoc.minecraft.dlibcustomextension.internal;

import net.kyori.adventure.text.Component;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

/**
 * Internal logger of the library.
 */
@ApiStatus.Internal
public final class LoggerUtils {

    private static boolean DEBUG = false;

    private static final Logger LOGGER = LoggerFactory.getLogger("DLibCustomExtensionLogger");

    private LoggerUtils() {
    }

    public static void setDebug(final boolean status) {
        DEBUG = status;
        debug("Set debug mode to %s".formatted(status));
    }

    public static boolean isDebugEnabled() {
        return DEBUG;
    }

    public static void debug(final String message) {
        if (!DEBUG) {
            return;
        }
        log(Level.INFO, "[DEBUG] " + message, null);
    }

    public static void info(final JavaPlugin javaPlugin, final Component message) {
        javaPlugin.getComponentLogger().info(Component.text("[{}] {}"), getCallerClassSimpleName(), message);
    }

    public static void info(final String message) {
        log(Level.INFO, message, null);
    }

    public static void info(final String message, final Throwable throwable) {
        log(Level.INFO, message, throwable);
    }

    public static void warn(final String message) {
        log(Level.WARN, message, null);
    }

    public static void warn(final String message, final Throwable throwable) {
        log(Level.WARN, message, throwable);
    }

    public static void error(final String message) {
        log(Level.ERROR, message, null);
    }

    public static void error(final String message, final Throwable throwable) {
        log(Level.ERROR, message, throwable);
    }

    private static void log(final Level level, final String message, final @Nullable Throwable throwable) {
        LOGGER.atLevel(level).setCause(throwable).log("[{}] {}", getCallerClassSimpleName(), message);
    }

    private static String getCallerClassSimpleName() {
        final Class<?> callerClass = getCallerClass();
        return callerClass == null ? "Unknown" : callerClass.getSimpleName();
    }

    private static @Nullable Class<?> getCallerClass() {
        final StackWalker walker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
        return walker.walk(stream -> stream
                .<Class<?>>map(StackWalker.StackFrame::getDeclaringClass)
                .filter(type -> type != LoggerUtils.class)
                .findFirst()
                .orElse(null));
    }


}
