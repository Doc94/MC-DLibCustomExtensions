package dev.mrdoc.minecraft.dlibcustomextension.items.commands;

import dev.mrdoc.minecraft.dlibcustomextension.items.commands.arguments.CustomItemClassArgument;
import dev.mrdoc.minecraft.dlibcustomextension.items.classes.AbstractCustomItem;
import dev.mrdoc.minecraft.dlibcustomextension.recipes.RecipeBrowser;
import dev.mrdoc.minecraft.dlibcustomextension.recipes.RecipePreview;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.paper.arguments.CustomArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("displayitemcustom")
@Description("Display the recipe of a custom item or browse all custom items")
public class DisplayItemCustomCommand {

    @Executes
    @Permission("dlibcustomextensions.items.command.displaycustom")
    public void browse(final @Executor Player player) {
        RecipeBrowser.openItemDialog(player);
    }

    @Executes
    @Permission("dlibcustomextensions.items.command.displaycustom")
    public void display(
            final @Executor Player player,
            @CustomArg(CustomItemClassArgument.class) final AbstractCustomItem item
    ) {
        RecipePreview.open(player, item);
    }
}
