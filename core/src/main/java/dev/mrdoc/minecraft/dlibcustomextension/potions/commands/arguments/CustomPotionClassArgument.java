package dev.mrdoc.minecraft.dlibcustomextension.potions.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.mrdoc.minecraft.dlibcustomextension.potions.CustomPotionsManager;
import dev.mrdoc.minecraft.dlibcustomextension.potions.classes.AbstractCustomPotion;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class CustomPotionClassArgument implements CustomArgumentType.Converted<AbstractCustomPotion, String> {

    private static final DynamicCommandExceptionType INVALID_POTION = new DynamicCommandExceptionType(
            value -> new LiteralMessage("Custom potion ID \"%s\" is invalid.".formatted(value))
    );

    @Override
    public AbstractCustomPotion convert(final String input) throws CommandSyntaxException {
        return CustomPotionsManager.getCustomPotion(input.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> INVALID_POTION.create(input));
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
        CustomPotionsManager.getNamespacedKeys().stream()
                .map(key -> key.getKey().toLowerCase(Locale.ROOT))
                .filter(key -> key.startsWith(remaining))
                .forEach(builder::suggest);
        return builder.buildFuture();
    }
}
