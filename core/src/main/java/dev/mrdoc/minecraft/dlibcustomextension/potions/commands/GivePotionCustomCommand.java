package dev.mrdoc.minecraft.dlibcustomextension.potions.commands;

import dev.mrdoc.minecraft.dlibcustomextension.potions.commands.arguments.CustomPotionArgument;
import java.util.Collection;
import java.util.List;
import java.util.OptionalInt;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.paper.arguments.CustomArg;
import net.strokkur.commands.arguments.IntArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Command("givepotion")
@Description("Give a custom potion to a player")
public class GivePotionCustomCommand {

    @Executes
    @Permission("dlibcustomextensions.potions.command.givecustomitem")
    public void execute(
            final CommandSender sender,
            final List<Player> targets,
            @CustomArg(CustomPotionArgument.class) final ItemStack item,
            @IntArg(min = 1) final OptionalInt amount
    ) {
        final int itemAmount = amount.orElse(1);
        item.setAmount(itemAmount);

        final Collection<Player> players = targets;
        if (players.isEmpty()) {
            sender.sendMessage(Component.translatable("argument.entity.notfound.player", NamedTextColor.RED));
            return;
        }

        players.forEach(player -> player.getInventory().addItem(item));

        final Component message = players.size() > 1
                ? Component.translatable("commands.give.success.multiple", Component.text(itemAmount), item.displayName(), Component.text(players.size()))
                : Component.translatable("commands.give.success.single", Component.text(itemAmount), item.displayName(), players.iterator().next().teamDisplayName());
        sender.sendMessage(message);
    }
}
