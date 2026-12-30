package dev.mrdoc.minecraft.dlibcustomextension.recipes;

import dev.mrdoc.minecraft.dlibcustomextension.DLibCustomExtensionManager;
import dev.mrdoc.minecraft.dlibcustomextension.items.CustomItemsManager;
import dev.mrdoc.minecraft.dlibcustomextension.items.classes.AbstractCustomItem;
import dev.mrdoc.minecraft.dlibcustomextension.potions.CustomPotionsManager;
import dev.mrdoc.minecraft.dlibcustomextension.potions.classes.AbstractCustomPotion;
import dev.mrdoc.minecraft.dlibcustomextension.internal.LoggerUtils;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Builds and opens dialogs that list the custom items or potions with a recipe.
 * Selecting an entry opens its recipe preview through {@link RecipePreview}.
 */
public final class RecipeBrowser {

    private static final int BUTTON_WIDTH = 200;
    private static final int MIN_BUTTON_WIDTH = 50;
    private static final int MAX_ROW_WIDTH = 400;
    private static final int COLUMN_GAP = 4;
    private static final int CHAR_WIDTH = 6;
    private static final int BUTTON_PADDING = 24;
    private static final int COLUMNS = 2;
    private static final int ITEM_SIZE = 32;
    private static final int DESCRIPTION_WIDTH = 200;

    private static final ClickCallback.Options CALLBACK_OPTIONS = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .lifetime(Duration.ofMinutes(30))
            .build();

    private RecipeBrowser() {
    }

    /**
     * Creates, without opening it, a dialog with every enabled custom item that has a recipe.
     *
     * @return the dialog
     */
    public static Dialog createItemDialog() {
        return createItemDialog(item -> true);
    }

    /**
     * Creates, without opening it, a dialog with the enabled custom items that have a recipe and match the filter.
     *
     * @param filter additional filter for the listed items
     * @return the dialog
     */
    public static Dialog createItemDialog(final Predicate<AbstractCustomItem> filter) {
        return createItemDialog(filter, SelectMode.DETAIL);
    }

    /**
     * Creates, without opening it, a dialog with the enabled custom items that have a recipe and match the filter.
     *
     * @param filter additional filter for the listed items
     * @param mode   what happens when an item is selected, unless the item defines its own mode
     * @return the dialog
     */
    public static Dialog createItemDialog(final Predicate<AbstractCustomItem> filter, final SelectMode mode) {
        return createItemDialog(filter, mode, COLUMNS);
    }

    /**
     * Creates, without opening it, a dialog with the enabled custom items that have a recipe and match the filter.
     *
     * @param filter  additional filter for the listed items
     * @param mode    what happens when an item is selected, unless the item defines its own mode
     * @param columns the button columns of the levels whose category does not define its own, at least 1
     * @return the dialog
     * @throws IllegalArgumentException if the columns are out of range
     */
    public static Dialog createItemDialog(final Predicate<AbstractCustomItem> filter, final SelectMode mode, final int columns) {
        validateColumns(columns);
        final List<Entry> entries = CustomItemsManager.getCustomItems().stream()
                .filter(item -> item.getRecipe() != null && item.isEnabled())
                .filter(filter)
                .sorted(Comparator.comparing(item -> item.getKey().asString()))
                .map(item -> new Entry(item.getItem(), item.getCategory(), item.getListing(), resolve(item.getListing(), mode), player -> RecipePreview.open(player, item)))
                .toList();
        return buildDialog(Component.translatable("dlce.recipes.browser.items.title"), entries, columns);
    }

    /**
     * Opens the item recipes dialog to a player using a filter, a select mode and a number of columns.
     *
     * @param player  the player
     * @param filter  additional filter for the listed items
     * @param mode    what happens when an item is selected, unless the item defines its own mode
     * @param columns the button columns of the levels whose category does not define its own, at least 1
     * @throws IllegalArgumentException if the columns are out of range
     */
    public static void openItemDialog(final Player player, final Predicate<AbstractCustomItem> filter, final SelectMode mode, final int columns) {
        player.showDialog(createItemDialog(filter, mode, columns));
    }

    /**
     * Opens the item recipes dialog to a player.
     *
     * @param player the player
     */
    public static void openItemDialog(final Player player) {
        player.showDialog(createItemDialog());
    }

    /**
     * Opens the item recipes dialog to a player using a select mode.
     *
     * @param player the player
     * @param mode   what happens when an item is selected, unless the item defines its own mode
     */
    public static void openItemDialog(final Player player, final SelectMode mode) {
        player.showDialog(createItemDialog(item -> true, mode));
    }

    /**
     * Opens the item recipes dialog to a player using a filter.
     *
     * @param player the player
     * @param filter additional filter for the listed items
     */
    public static void openItemDialog(final Player player, final Predicate<AbstractCustomItem> filter) {
        player.showDialog(createItemDialog(filter));
    }

    /**
     * Opens the item recipes dialog to a player using a filter and a select mode.
     *
     * @param player the player
     * @param filter additional filter for the listed items
     * @param mode   what happens when an item is selected, unless the item defines its own mode
     */
    public static void openItemDialog(final Player player, final Predicate<AbstractCustomItem> filter, final SelectMode mode) {
        player.showDialog(createItemDialog(filter, mode));
    }

    /**
     * Creates, without opening it, a dialog with every enabled custom potion.
     *
     * @return the dialog
     */
    public static Dialog createPotionDialog() {
        return createPotionDialog(potion -> true);
    }

    /**
     * Creates, without opening it, a dialog with the enabled custom potions that match the filter.
     *
     * @param filter additional filter for the listed potions
     * @return the dialog
     */
    public static Dialog createPotionDialog(final Predicate<AbstractCustomPotion> filter) {
        return createPotionDialog(filter, SelectMode.DETAIL);
    }

    /**
     * Creates, without opening it, a dialog with the enabled custom potions that match the filter.
     *
     * @param filter additional filter for the listed potions
     * @param mode   what happens when a potion is selected, unless the potion defines its own mode
     * @return the dialog
     */
    public static Dialog createPotionDialog(final Predicate<AbstractCustomPotion> filter, final SelectMode mode) {
        return createPotionDialog(filter, mode, COLUMNS);
    }

    /**
     * Creates, without opening it, a dialog with the enabled custom potions that match the filter.
     *
     * @param filter  additional filter for the listed potions
     * @param mode    what happens when a potion is selected, unless the potion defines its own mode
     * @param columns the button columns of the levels whose category does not define its own, at least 1
     * @return the dialog
     * @throws IllegalArgumentException if the columns are out of range
     */
    public static Dialog createPotionDialog(final Predicate<AbstractCustomPotion> filter, final SelectMode mode, final int columns) {
        validateColumns(columns);
        final List<Entry> entries = CustomPotionsManager.getCustomPotions().stream()
                .filter(potion -> CustomPotionsManager.isItemEnable(potion.getKey().value()))
                .filter(filter)
                .sorted(Comparator.comparing(potion -> potion.getKey().asString()))
                .map(potion -> new Entry(potion.getItem(), potion.getCategory(), potion.getListing(), resolve(potion.getListing(), mode), player -> RecipePreview.open(player, potion)))
                .toList();
        return buildDialog(Component.translatable("dlce.recipes.browser.potions.title"), entries, columns);
    }

    /**
     * Opens the potion recipes dialog to a player using a filter, a select mode and a number of columns.
     *
     * @param player  the player
     * @param filter  additional filter for the listed potions
     * @param mode    what happens when a potion is selected, unless the potion defines its own mode
     * @param columns the button columns of the levels whose category does not define its own, at least 1
     * @throws IllegalArgumentException if the columns are out of range
     */
    public static void openPotionDialog(final Player player, final Predicate<AbstractCustomPotion> filter, final SelectMode mode, final int columns) {
        player.showDialog(createPotionDialog(filter, mode, columns));
    }

    /**
     * Opens the potion recipes dialog to a player.
     *
     * @param player the player
     */
    public static void openPotionDialog(final Player player) {
        player.showDialog(createPotionDialog());
    }

    /**
     * Opens the potion recipes dialog to a player using a select mode.
     *
     * @param player the player
     * @param mode   what happens when a potion is selected, unless the potion defines its own mode
     */
    public static void openPotionDialog(final Player player, final SelectMode mode) {
        player.showDialog(createPotionDialog(_ -> true, mode));
    }

    /**
     * Opens the potion recipes dialog to a player using a filter.
     *
     * @param player the player
     * @param filter additional filter for the listed potions
     */
    public static void openPotionDialog(final Player player, final Predicate<AbstractCustomPotion> filter) {
        player.showDialog(createPotionDialog(filter));
    }

    /**
     * Opens the potion recipes dialog to a player using a filter and a select mode.
     *
     * @param player the player
     * @param filter additional filter for the listed potions
     * @param mode   what happens when a potion is selected, unless the potion defines its own mode
     */
    public static void openPotionDialog(final Player player, final Predicate<AbstractCustomPotion> filter, final SelectMode mode) {
        player.showDialog(createPotionDialog(filter, mode));
    }

    private record Entry(
            ItemStack item,
            @Nullable RecipeCategory category,
            RecipeListing listing,
            SelectMode mode,
            Consumer<Player> onSelect
    ) {
    }

    private static SelectMode resolve(final RecipeListing listing, final SelectMode browserMode) {
        return listing.selectMode() != null ? listing.selectMode() : browserMode;
    }

    private static void validateColumns(final int columns) {
        if (columns < 1) {
            throw new IllegalArgumentException("Columns must be at least 1, got " + columns);
        }
    }

    private static Dialog buildDialog(final Component title, final List<Entry> entries, final int columns) {
        warnConflictingCategories(entries);
        return createLevel(title, entries, null, null, columns);
    }

    // Categories are matched by key, so two different definitions with the same key are reported
    private static void warnConflictingCategories(final List<Entry> entries) {
        final Map<Key, RecipeCategory> seen = new HashMap<>();
        for (final Entry entry : entries) {
            if (entry.category() == null) {
                continue;
            }
            for (final RecipeCategory category : entry.category().path()) {
                final RecipeCategory previous = seen.putIfAbsent(category.key(), category);
                if (previous != null && !Objects.equals(parentKey(previous), parentKey(category))) {
                    LoggerUtils.warn("Recipe category [%s] is defined with different parents, using the first one found".formatted(category.key().asString()));
                }
            }
        }
    }

    private static @Nullable Key parentKey(final RecipeCategory category) {
        return category.parent() == null ? null : category.parent().key();
    }

    /**
     * Creates the dialog for a category level: its sub categories first and then its own entries.
     *
     * @param current the category to show, or {@code null} for the root
     * @param parent  creates the dialog of the previous level, or {@code null} for the root
     */
    private static Dialog createLevel(
            final Component rootTitle,
            final List<Entry> entries,
            final @Nullable RecipeCategory current,
            final @Nullable Supplier<Dialog> parent,
            final int defaultColumns
    ) {
        final Map<Key, RecipeCategory> children = new LinkedHashMap<>();
        final List<Entry> direct = new ArrayList<>();
        for (final Entry entry : entries) {
            final List<RecipeCategory> path = entry.category() == null ? List.of() : entry.category().path();
            int index = -1;
            if (current != null) {
                index = indexOfKey(path, current.key());
                if (index < 0) {
                    continue;
                }
            }
            if (index + 1 >= path.size()) {
                direct.add(entry);
            } else {
                final RecipeCategory child = path.get(index + 1);
                children.putIfAbsent(child.key(), child);
            }
        }

        Component title = rootTitle;
        if (current != null) {
            title = rootTitle.append(Component.text(" - ")).append(Component.join(JoinConfiguration.separator(Component.text(" > ")), current.path().stream().map(RecipeCategory::displayName).toList()));
        }

        if (children.isEmpty() && direct.isEmpty()) {
            final DialogBase emptyBase = DialogBase.builder(title)
                    .body(List.of(DialogBody.plainMessage(Component.translatable("dlce.recipes.browser.empty"))))
                    .build();
            return Dialog.create(factory -> factory.empty().base(emptyBase).type(DialogType.notice()));
        }

        final Supplier<Dialog> self = () -> createLevel(rootTitle, entries, current, parent, defaultColumns);
        final List<RecipeCategory> sortedChildren = children.values().stream()
                .sorted(Comparator.comparingInt(RecipeCategory::order).thenComparing(category -> category.key().asString()))
                .toList();
        final List<Component> childLabels = new ArrayList<>();
        for (final RecipeCategory child : sortedChildren) {
            final long count = entries.stream().filter(entry -> entry.category() != null && indexOfKey(entry.category().path(), child.key()) >= 0).count();
            childLabels.add(child.displayName().append(Component.text(" (" + count + ")")));
        }
        final List<Component> entryLabels = direct.stream().map(entry -> entry.listing().decorate(displayName(entry.item()))).toList();
        final int columns = current != null && current.columns() > 0 ? current.columns() : defaultColumns;
        final int buttonWidth = buttonWidth(Stream.concat(childLabels.stream(), entryLabels.stream()).toList(), columns);

        final List<ActionButton> buttons = new ArrayList<>();
        int childIndex = 0;
        for (final RecipeCategory child : sortedChildren) {
            final DialogAction action = DialogAction.customClick((view, audience) -> {
                if (audience instanceof final Player player) {
                    player.showDialog(createLevel(rootTitle, entries, child, self, defaultColumns));
                }
            }, CALLBACK_OPTIONS);
            buttons.add(ActionButton.builder(childLabels.get(childIndex++))
                    .width(buttonWidth)
                    .action(action)
                    .build());
        }
        for (int i = 0; i < direct.size(); i++) {
            buttons.add(toButton(direct.get(i), entryLabels.get(i), buttonWidth, self));
        }
        final ActionButton exitButton;
        if (parent == null) {
            exitButton = ActionButton.builder(Component.translatable("dlce.recipes.browser.close")).build();
        } else {
            exitButton = ActionButton.builder(Component.translatable("dlce.recipes.browser.back"))
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player player) {
                            player.showDialog(parent.get());
                        }
                    }, CALLBACK_OPTIONS))
                    .build();
        }

        final DialogBase dialogBase = DialogBase.builder(title).build();
        return Dialog.create(factory -> factory.empty().base(dialogBase)
                .type(DialogType.multiAction(buttons).columns(columns).exitAction(exitButton).build()));
    }

    private static int indexOfKey(final List<RecipeCategory> path, final Key key) {
        for (int i = 0; i < path.size(); i++) {
            if (path.get(i).key().equals(key)) {
                return i;
            }
        }
        return -1;
    }

    private static int buttonWidth(final List<Component> labels, final int columns) {
        final PlainTextComponentSerializer serializer = PlainTextComponentSerializer.plainText();
        final int longest = labels.stream().mapToInt(label -> serializer.serialize(label).length()).max().orElse(0);
        // The whole row must fit in the smallest window (854px at GUI scale 2), the dialog does not scroll horizontally
        final int maxWidth = Math.max(MIN_BUTTON_WIDTH, (MAX_ROW_WIDTH - COLUMN_GAP * (columns - 1)) / columns);
        return Math.clamp((long) longest * CHAR_WIDTH + BUTTON_PADDING, Math.min(BUTTON_WIDTH, maxWidth), maxWidth);
    }

    private static ActionButton toButton(final Entry entry, final Component label, final int width, final Supplier<Dialog> listSupplier) {
        final DialogAction action = DialogAction.customClick((view, audience) -> {
            if (audience instanceof final Player player) {
                if (entry.mode() == SelectMode.RECIPE) {
                    openRecipe(entry, player);
                } else {
                    player.showDialog(createDetailDialog(entry, listSupplier));
                }
            }
        }, CALLBACK_OPTIONS);

        return ActionButton.builder(label)
                .width(width)
                .action(action)
                .build();
    }

    // Next tick so the dialog closing does not also close the opened preview
    private static void openRecipe(final Entry entry, final Player player) {
        Bukkit.getScheduler().runTask(DLibCustomExtensionManager.getPluginInstance(), () -> entry.onSelect().accept(player));
    }

    // Item bodies render the real item model, unlike button labels which can only use sprites
    private static Dialog createDetailDialog(final Entry entry, final Supplier<Dialog> listSupplier) {
        final DialogBase base = DialogBase.builder(displayName(entry.item()))
                .body(List.of(DialogBody.item(entry.item())
                        .description(DialogBody.plainMessage(describe(entry), DESCRIPTION_WIDTH))
                        .showDecorations(false)
                        .showTooltip(false)
                        .width(ITEM_SIZE)
                        .height(ITEM_SIZE)
                        .build()))
                .build();

        final ActionButton viewButton = ActionButton.builder(Component.translatable("dlce.recipes.browser.view"))
                .width(BUTTON_WIDTH / 2)
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof final Player player) {
                        openRecipe(entry, player);
                    }
                }, CALLBACK_OPTIONS))
                .build();

        final ActionButton backButton = ActionButton.builder(Component.translatable("dlce.recipes.browser.back"))
                .width(BUTTON_WIDTH / 2)
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof final Player player) {
                        player.showDialog(listSupplier.get());
                    }
                }, CALLBACK_OPTIONS))
                .build();

        return Dialog.create(factory -> factory.empty().base(base).type(DialogType.confirmation(viewButton, backButton)));
    }

    private static Component describe(final Entry entry) {
        final ItemStack item = entry.item();
        Component description = displayName(item);
        List<Component> lines = entry.listing().detail();
        if (lines.isEmpty()) {
            final ItemLore lore = item.getData(DataComponentTypes.LORE);
            lines = lore != null ? lore.lines() : List.of();
        }
        for (final Component line : lines) {
            description = description.appendNewline().append(line);
        }
        return description;
    }

    private static Component displayName(final ItemStack item) {
        Component name = item.getData(DataComponentTypes.CUSTOM_NAME);
        if (name == null) {
            name = item.getData(DataComponentTypes.ITEM_NAME);
        }
        return name != null ? name : Component.translatable(item.translationKey());
    }
}
