package dev.mrdoc.minecraft.dlibcustomextension.items.commands;

import dev.mrdoc.minecraft.dlibcustomextension.items.commands.arguments.CustomItemArgument;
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

@Command("givecustom")
@Description("Give a custom item to a player")
public class GiveItemCustomCommand {

    @Executes
    @Permission("dlibcustomextensions.items.command.givecustomitem")
    public void execute(
            final CommandSender sender,
            final List<Player> targets,
            @CustomArg(CustomItemArgument.class) final ItemStack item,
            @IntArg(min = 1) final OptionalInt amount
    ) {
        final int itemAmount = amount.orElse(1);
        item.setAmount(itemAmount);

        if (targets.isEmpty()) {
            sender.sendMessage(Component.translatable("argument.entity.notfound.player", NamedTextColor.RED));
            return;
        }

        targets.forEach(player -> player.getInventory().addItem(item));

        final Component message = targets.size() > 1
                ? Component.translatable("commands.give.success.multiple", Component.text(itemAmount), item.displayName(), Component.text(targets.size()))
                : Component.translatable("commands.give.success.single", Component.text(itemAmount), item.displayName(), targets.getFirst().teamDisplayName());
        sender.sendMessage(message);
    }
}
