package dev.mrdoc.minecraft.dlibcustomextension.items;

import dev.mrdoc.minecraft.dlibcustomextension.DLibCustomExtensionManager;
import dev.mrdoc.minecraft.dlibcustomextension.items.annotations.CustomItemContainer;
import dev.mrdoc.minecraft.dlibcustomextension.items.annotations.CustomItemContainerProcessor;
import dev.mrdoc.minecraft.dlibcustomextension.items.classes.AbstractCustomItem;
import dev.mrdoc.minecraft.dlibcustomextension.items.commands.DisplayItemCustomCommandBrigadier;
import dev.mrdoc.minecraft.dlibcustomextension.items.commands.GiveItemCustomCommandBrigadier;
import dev.mrdoc.minecraft.dlibcustomextension.recipes.RecipePreview;
import dev.mrdoc.minecraft.dlibcustomextension.utils.AnnotationProcessorUtil;
import dev.mrdoc.minecraft.dlibcustomextension.internal.LoggerUtils;
import dev.mrdoc.minecraft.dlibcustomextension.utils.persistence.KeyPersistentDataType;
import io.papermc.paper.persistence.PersistentDataKey;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.SneakyThrows;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

/**
 * The CustomItemsManager class is responsible for managing custom items in the plugin.
 * It provides methods for loading, managing, querying, and interacting with custom items.
 * The manager also handles custom item configuration, persistence, and registration.
 */
public class CustomItemsManager {

    private static @Nullable PersistentDataKey<Key> PERSISTENT_DATA_KEY_CUSTOM_ITEM;

    private static final HashSet<AbstractCustomItem> CUSTOM_ITEMS = new HashSet<>();

    // Config
    private static final String CONFIG_FILE_NAME = "config-custom-items.yaml";
    private static @Nullable YamlConfigurationLoader CONFIG_LOADER;
    private static @Nullable CommentedConfigurationNode CONFIG_NODE;
    private static @Nullable CustomItemConfig CONFIG;

    /**
     * Loads and initializes the manager, its configuration, items, and events.
     */
    public static void load() {
        final NamespacedKey customItemManagerKey = new NamespacedKey(DLibCustomExtensionManager.getPluginInstance(), "custom_item");
        PERSISTENT_DATA_KEY_CUSTOM_ITEM = PersistentDataKey.of(customItemManagerKey, KeyPersistentDataType.KEY_CONTAINER);
        loadConfig();
        loadAllCustomItems();
        registerAllRecipes();
        registerAllCommands();
        RecipePreview.register();
        Bukkit.getPluginManager().registerEvents(new CustomItemsListener(), DLibCustomExtensionManager.getPluginInstance());
    }

    /**
     * Gets the persistent data key used for registering the item name in the custom class.
     *
     * @return the persistent data key for custom items
     */
    public static PersistentDataKey<Key> getPersistentDataKey() {
        return Objects.requireNonNull(PERSISTENT_DATA_KEY_CUSTOM_ITEM);
    }

    /**
     * Saves the current custom item configuration to the file.
     */
    @SneakyThrows
    public static void saveConfig() {
        Objects.requireNonNull(CONFIG_NODE).set(CustomItemConfig.class, CONFIG); // Update the backing node
        Objects.requireNonNull(CONFIG_LOADER).save(CONFIG_NODE); // Write to the original file
    }

    /**
     * Loads the custom item configuration from the file.
     */
    @SneakyThrows
    private static void loadConfig() {
        CONFIG_LOADER = YamlConfigurationLoader.builder()
                .path(new File(DLibCustomExtensionManager.getPluginInstance().getDataFolder(), CONFIG_FILE_NAME).toPath())
                .build();

        CONFIG_NODE = CONFIG_LOADER.load(); // Load from file
        CONFIG = CONFIG_NODE.get(CustomItemConfig.class); // Populate object
        saveConfig(); // force a save
    }

    /**
     * Reloads the custom item configuration from the file.
     */
    @SneakyThrows
    public static void reloadConfig() {
        CONFIG_LOADER = YamlConfigurationLoader.builder()
                .path(new File(DLibCustomExtensionManager.getPluginInstance().getDataFolder(), CONFIG_FILE_NAME).toPath())
                .build();

        CONFIG_NODE = CONFIG_LOADER.load(); // Load from a file
        CONFIG = CONFIG_NODE.get(CustomItemConfig.class); // Populate object
    }

    /**
     * Scans and retrieves all classes extending {@link AbstractCustomItem} from the specified path.
     *
     * @param classLoader the class loader to use for scanning
     * @return a set of custom item classes
     */
    @SuppressWarnings("unchecked")
    @SneakyThrows
    private static Set<Class<? extends AbstractCustomItem>> getClasses(final ClassLoader classLoader) {
        final List<String> classNames = AnnotationProcessorUtil.getClassesInPath(classLoader, CustomItemContainerProcessor.PATH);

        if (classNames.isEmpty()) {
            return Set.of();
        }

        final Set<Class<? extends AbstractCustomItem>> classes = new HashSet<>();
        for (final String className : classNames) {
            try {
                Class<? extends AbstractCustomItem> aClass = (Class<? extends AbstractCustomItem>) Class.forName(className, true, classLoader);
                classes.add(aClass);
            } catch (Throwable e) {
                LoggerUtils.warn("Cannot get the class for %s".formatted(className), e);
            }
        }

        return classes;
    }

    /**
     * Scans, instantiates, and loads all custom items into the manager.
     */
    public static void loadAllCustomItems() {
        Set<Class<? extends AbstractCustomItem>> reflectionCustomItems = getClasses(DLibCustomExtensionManager.getInstance().getClassLoader());

        Set<Class<? extends AbstractCustomItem>> loadedClasses = new HashSet<>();
        Set<Class<? extends AbstractCustomItem>> failedClasses = new HashSet<>();

        while (!reflectionCustomItems.isEmpty()) {
            Iterator<Class<? extends AbstractCustomItem>> iterator = reflectionCustomItems.iterator();

            while (iterator.hasNext()) {
                Class<? extends AbstractCustomItem> itemClass = iterator.next();
                CustomItemContainer annotation = itemClass.getAnnotation(CustomItemContainer.class);
                Class<? extends AbstractCustomItem>[] dependencies = annotation.depends();

                boolean dependenciesLoaded = Arrays.stream(dependencies)
                        .allMatch(dep -> loadedClasses.contains(dep) || (!annotation.strongDependency() && failedClasses.contains(dep)));

                if (dependenciesLoaded) {
                    try {
                        AbstractCustomItem customItem = itemClass.getConstructor().newInstance();
                        CUSTOM_ITEMS.add(customItem);  // Añadir directamente a CUSTOM_ITEMS
                        loadedClasses.add(itemClass);
                        iterator.remove();
                    } catch (Exception e) {
                        LoggerUtils.warn("Cannot load [%s] item custom".formatted(itemClass.getSimpleName()), e);
                        failedClasses.add(itemClass);
                        iterator.remove();
                    }
                }
            }
        }

        LoggerUtils.info("Loaded " + CustomItemsManager.CUSTOM_ITEMS.size() + " custom items.");
    }

    /**
     * Gets the class for a custom item.
     *
     * @param internalName custom item name
     * @return an Optional
     */
    public static Optional<AbstractCustomItem> getCustomItem(final @Nullable String internalName) {
        if (internalName == null || internalName.isEmpty()) {
            return Optional.empty();
        }
        return CUSTOM_ITEMS.stream().filter(baseItem -> baseItem.getKey().value().equalsIgnoreCase(internalName) || baseItem.getKey().asString().equalsIgnoreCase(internalName)).findFirst();
    }

    /**
     * Get the custom item class instance.
     *
     * @param baseItemClass the class
     * @param <T>           class type
     * @return an optional with the instance
     */
    public static <T extends AbstractCustomItem> Optional<T> getCustomItem(final Class<T> baseItemClass) {
        return CUSTOM_ITEMS.stream().filter(baseItem -> baseItem.getClass().equals(baseItemClass)).map(baseItemClass::cast).findFirst();
    }

    /**
     * Get the custom item class from an item if is available.
     *
     * @param itemStack the itemstack
     * @return an optional with the class
     */
    public static Optional<AbstractCustomItem> getCustomItem(final @Nullable ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return Optional.empty();
        }

        Key key = getInternalKey(itemStack);

        if (key == null) {
            return Optional.empty();
        }

        return CustomItemsManager.getCustomItem(key.asString());
    }

    /**
     * Returns if name is part of an enabled item custom.
     *
     * @param internalName the internal name
     * @return {@code true} if item with this name is enabled
     */
    public static boolean isItemEnable(final String internalName) {
        if (CONFIG != null && !CONFIG.isEnabled()) {
            return true;
        }
        return CONFIG != null && CONFIG.getNameItems().stream().anyMatch(internalName::equalsIgnoreCase);
    }

    /**
     * Returns if an item is a custom item.
     *
     * @param item the itemstack
     * @return {@code true} if item is custom
     */
    public static boolean isCustomItem(final ItemStack item) {
        return CustomItemsManager.getInternalKey(item) != null;
    }

    /**
     * Gets the internal name if is valid.
     *
     * @param item ItemStack
     * @return the internal name or empty
     */
    public static @Nullable Key getInternalKey(final @Nullable ItemStack item) {
        if (item == null) {
            return null;
        }
        if (!item.getPersistentDataContainer().has(Objects.requireNonNull(PERSISTENT_DATA_KEY_CUSTOM_ITEM))) {
            return null;
        }
        return item.getPersistentDataContainer().get(PERSISTENT_DATA_KEY_CUSTOM_ITEM);
    }

    /**
     * Gets all the custom items registered.
     *
     * @return an unmodifiable collection of custom items
     */
    public static Collection<AbstractCustomItem> getCustomItems() {
        return Collections.unmodifiableSet(CUSTOM_ITEMS);
    }

    /**
     * Gets the keys of custom items registered.
     *
     * @return a set of keys
     */
    public static HashSet<NamespacedKey> getNamespacedKeys() {
        return CUSTOM_ITEMS.stream().map(AbstractCustomItem::getKey).map(key -> new NamespacedKey(key.namespace(), key.value())).collect(Collectors.toCollection(HashSet::new));
    }

    /**
     * Gets the item to give for players.
     *
     * @param internalName custom item name
     * @return an Optional
     */
    public static Optional<ItemStack> getItem(final String internalName) {
        return CUSTOM_ITEMS.stream().filter(baseItem -> baseItem.getKey().value().equalsIgnoreCase(internalName)).map(AbstractCustomItem::getItemForPlayer).map(ItemStack::clone).findAny();
    }

    /**
     * Gets the item to give for players.
     *
     * @param baseItemClass custom item instance
     * @return an Optional
     */
    public static <T extends AbstractCustomItem> Optional<ItemStack> getItem(final Class<T> baseItemClass) {
        return CustomItemsManager.getCustomItem(baseItemClass).map(AbstractCustomItem::getItemForPlayer).map(ItemStack::clone);
    }

    /**
     * Returns if a recipe is register by custom item.
     *
     * @param recipe the recipe
     * @return {@code true} if a recipe is from a custom item
     */
    public static boolean isRegisterRecipe(final Recipe recipe) {
        return CUSTOM_ITEMS.stream().filter(abstractCustomItem -> abstractCustomItem.getRecipe() != null).anyMatch(baseRecipe -> baseRecipe.getRecipe().equals(recipe));
    }

    /**
     * Handle the recipe for a player.
     *
     * @param player player to handle
     */
    public static void handleAvailableRecipes(final Player player) {
        for (AbstractCustomItem customItem : CUSTOM_ITEMS) {
            if (customItem.isEnabled()) {
                if (customItem.isAutoDiscoverRecipe()) {
                    customItem.discoverRecipe(player);
                }
            } else {
                customItem.undiscoverRecipe(player);
            }
        }
    }

    /**
     * Gets the recipes
     *
     * @return list of recipes
     */
    public static List<Recipe> getRecipes() {
        return CUSTOM_ITEMS.stream().map(AbstractCustomItem::getRecipe).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     * Registers all custom item commands.
     */
    private static void registerAllCommands() {
        DLibCustomExtensionManager.getPluginInstance()
                .getLifecycleManager()
                .registerEventHandler(LifecycleEvents.COMMANDS.newHandler(event -> {
                            GiveItemCustomCommandBrigadier.register(event.registrar());
                            DisplayItemCustomCommandBrigadier.register(event.registrar());
                        })
                );

    }

    /**
     * Registers all custom item recipes.
     */
    public static void registerAllRecipes() {
        for (AbstractCustomItem customItem : CUSTOM_ITEMS) {
            try {
                customItem.registerRecipe();
            } catch (IllegalStateException ex) {
                LoggerUtils.warn("Cannot register the recipe for [%s]".formatted(customItem.getKey().asString()), ex);
            }
        }
    }

    /**
     * Unregisters all custom item recipes.
     */
    public static void unregisterAllRecipes() {
        for (AbstractCustomItem customItem : CUSTOM_ITEMS) {
            customItem.unRegisterRecipe();
        }
    }

}
