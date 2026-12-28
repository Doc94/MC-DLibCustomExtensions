package dev.mrdoc.minecraft.dlibcustomextension.potions.commands;

import dev.mrdoc.minecraft.dlibcustomextension.potions.commands.arguments.CustomPotionClassArgument;
import dev.mrdoc.minecraft.dlibcustomextension.potions.classes.AbstractCustomPotion;
import dev.mrdoc.minecraft.dlibcustomextension.recipes.RecipeBrowser;
import dev.mrdoc.minecraft.dlibcustomextension.recipes.RecipePreview;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.paper.arguments.CustomArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.entity.Player;

@Command("displaypotioncustom")
@Description("Display the recipe of a custom potion or browse all custom potions")
public class DisplayPotionCustomCommand {

    @Executes
    @Permission("dlibcustomextensions.potions.command.displaycustom")
    public void browse(final @Executor Player player) {
        RecipeBrowser.openPotionDialog(player);
    }

    @Executes
    @Permission("dlibcustomextensions.potions.command.displaycustom")
    public void display(
            final @Executor Player player,
            @CustomArg(CustomPotionClassArgument.class) final AbstractCustomPotion potion
    ) {
        RecipePreview.open(player, potion);
    }
}
