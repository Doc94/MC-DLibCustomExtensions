package dev.mrdoc.minecraft.dlibcustomextension.items.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.mrdoc.minecraft.dlibcustomextension.items.CustomItemsManager;
import dev.mrdoc.minecraft.dlibcustomextension.items.classes.AbstractCustomItem;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class CustomItemClassArgument implements CustomArgumentType.Converted<AbstractCustomItem, String> {

    private static final DynamicCommandExceptionType INVALID_ITEM = new DynamicCommandExceptionType(
            value -> new LiteralMessage("Custom item ID \"%s\" is invalid.".formatted(value))
    );

    @Override
    public AbstractCustomItem convert(final String input) throws CommandSyntaxException {
        return CustomItemsManager.getCustomItem(input.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> INVALID_ITEM.create(input));
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(
            final CommandContext<S> context,
            final SuggestionsBuilder builder
    ) {
        final String remaining = builder.getRemainingLowerCase();
        CustomItemsManager.getNamespacedKeys().stream()
                .map(key -> key.getKey().toLowerCase(Locale.ROOT))
                .filter(key -> key.startsWith(remaining))
                .forEach(builder::suggest);
        return builder.buildFuture();
    }
}
