package dev.yurisuika.raised.commands.suggestions;


import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.yurisuika.raised.config.Config;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.concurrent.CompletableFuture;

public class GroupSuggestion implements SerializableCustomSuggestion {

    public static final GroupSuggestion INSTANCE = new GroupSuggestion();
    public static final Type<GroupSuggestion> TYPE = SerializableCustomSuggestion.singletonType(GroupSuggestion.INSTANCE);

    public static <S> SuggestionProvider<S> suggestGroups() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> commandContext, SuggestionsBuilder suggestionsBuilder) {
        Config.getOptions().getGroups().keySet().forEach(group -> suggestionsBuilder.suggest(StringArgumentType.escapeIfRequired(group)));
        return suggestionsBuilder.buildFuture();
    }

    @Override
    public Type<? extends SerializableCustomSuggestion> type() {
        return TYPE;
    }

}