package dev.yurisuika.raised.commands.suggestions;


import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.yurisuika.raised.registry.LayerRegistry;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.Comparator;
import java.util.concurrent.CompletableFuture;

public class LayerSuggestion implements SerializableCustomSuggestion {

    public static final LayerSuggestion INSTANCE = new LayerSuggestion();
    public static final SerializableCustomSuggestion.Type<LayerSuggestion> TYPE = SerializableCustomSuggestion.singletonType(LayerSuggestion.INSTANCE);

    public static <S> SuggestionProvider<S> suggestLayers() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionContext.suggestResource(LayerRegistry.LAYERS.stream().sorted(Comparator.comparing(Identifier::toString)), suggestionsBuilder);
    }

    @Override
    public Type<? extends SerializableCustomSuggestion> type() {
        return TYPE;
    }

}