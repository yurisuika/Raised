package dev.yurisuika.raised.commands.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.yurisuika.raised.config.Config;
import dev.yurisuika.raised.registry.LayerRegistry;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.concurrent.CompletableFuture;

public class GroupLayerSuggestion implements SerializableCustomSuggestion {

    public static final GroupLayerSuggestion INSTANCE = new GroupLayerSuggestion();
    public static final SerializableCustomSuggestion.Type<GroupLayerSuggestion> TYPE = SerializableCustomSuggestion.singletonType(GroupLayerSuggestion.INSTANCE);

    public static <S> SuggestionProvider<S> suggestGroupLayers() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> commandContext, SuggestionsBuilder suggestionsBuilder) {
        String group = commandContext.getArgument("group", String.class);
        var groupOption = Config.getOptions().getGroups().get(group);
        if (groupOption == null) {
            return suggestionsBuilder.buildFuture();
        }
        return SuggestionContext.suggest(groupOption.getLayers().keySet().stream().filter(entry -> LayerRegistry.hasLayer(Identifier.tryParse(entry))), suggestionsBuilder);
    }

    @Override
    public Type<? extends SerializableCustomSuggestion> type() {
        return TYPE;
    }

}