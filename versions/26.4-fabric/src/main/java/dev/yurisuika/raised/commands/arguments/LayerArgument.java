package dev.yurisuika.raised.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.yurisuika.raised.registry.LayerRegistry;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class LayerArgument implements SerializableArgument.ContextFree<Identifier> {

    public static final LayerArgument INSTANCE = new LayerArgument();
    public static final SerializableArgument.Type<LayerArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public LayerArgument() {}

    public static ArgumentType<Identifier> layer() {
        return INSTANCE.toBrigadier();
    }

    public static Identifier getLayer(CommandContext<FabricClientCommandSource> context, String id) {
        return context.getArgument(id, Identifier.class);
    }

    @Override
    public Identifier parse(StringReader reader) throws CommandSyntaxException {
        Identifier layerName = Identifier.read(reader);
        if (LayerRegistry.hasLayer(layerName)) {
            return layerName;
        } else {
            throw new DynamicCommandExceptionType(object -> Component.translatable("commands.raised.layer.unknown", object)).createWithContext(reader, layerName);
        }
    }

    @Override
    public Type<? extends ContextFree<Identifier>> type() {
        return TYPE;
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionContext.suggestResource(LayerRegistry.LAYERS.stream().sorted(Comparator.comparing(Identifier::toString)), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return List.of("minecraft:hotbar", "appleskin:saturation_level", "farmersdelight:nourishment");
    }

}