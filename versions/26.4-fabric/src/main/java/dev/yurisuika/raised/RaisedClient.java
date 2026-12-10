package dev.yurisuika.raised;

import dev.yurisuika.raised.client.RaisedOptions;
import dev.yurisuika.raised.client.commands.RaisedCommand;
import dev.yurisuika.raised.client.gui.layer.Layers;
import dev.yurisuika.raised.client.gui.screens.SelectScreen;
import dev.yurisuika.raised.commands.arguments.*;
import dev.yurisuika.raised.commands.suggestions.GroupLayerSuggestion;
import dev.yurisuika.raised.commands.suggestions.GroupSuggestion;
import dev.yurisuika.raised.commands.suggestions.LayerSuggestion;
import dev.yurisuika.raised.commands.suggestions.RaisedSuggestionTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class RaisedClient implements ClientModInitializer {

    public static void registerKeyMappings() {
        KeyMappingHelper.registerKeyMapping(RaisedOptions.OPTIONS);
    }

    public static void registerInputEvents() {
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while (RaisedOptions.OPTIONS.consumeClick()) {
                minecraft.gui.setScreen(new SelectScreen(null));
            }
        });
    }

    public static void registerSuggestionTypes() {
        Registry.register(BuiltInRegistries.COMMAND_SUGGESTION_TYPE, RaisedSuggestionTypes.GROUP, GroupSuggestion.TYPE);
        Registry.register(BuiltInRegistries.COMMAND_SUGGESTION_TYPE, RaisedSuggestionTypes.GROUP_LAYER, GroupLayerSuggestion.TYPE);
        Registry.register(BuiltInRegistries.COMMAND_SUGGESTION_TYPE, RaisedSuggestionTypes.LAYER, LayerSuggestion.TYPE);
    }

    public static void registerArgumentTypes() {
         Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, RaisedArgumentTypes.GROUP, GroupArgument.TYPE);
         Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, RaisedArgumentTypes.LAYER, LayerArgument.TYPE);
         Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, RaisedArgumentTypes.POSITION, PositionArgument.TYPE);
         Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, RaisedArgumentTypes.SELECTION_INDICATOR, SelectionIndicatorArgument.TYPE);
    }

    public static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register(RaisedCommand::register);
    }

    public static void registerLayers() {
        Layers.boostrap();
    }

    @Override
    public void onInitializeClient() {
        registerKeyMappings();
        registerInputEvents();
        registerSuggestionTypes();
        registerArgumentTypes();
        registerCommands();
        registerLayers();
    }

}