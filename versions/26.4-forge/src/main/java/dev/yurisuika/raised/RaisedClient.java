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
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.registries.RegisterEvent;

public class RaisedClient {

    @Mod.EventBusSubscriber(modid = Raised.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class GameEvents {

        @SubscribeEvent
        public static void registerInputEvents(InputEvent.Key event) {
            while (RaisedOptions.OPTIONS.consumeClick()) {
                Minecraft.getInstance().gui.setScreen(new SelectScreen(null));
            }
        }

        @SubscribeEvent
        public static void registerCommands(RegisterClientCommandsEvent event) {
            RaisedCommand.register(event.getDispatcher(), event.getBuildContext());
        }

        @SubscribeEvent
        public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(RaisedOptions.OPTIONS);
        }

    }

    @Mod.EventBusSubscriber(modid = Raised.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModEvents {

        @SubscribeEvent
        public static void registerSuggestionTypes(RegisterEvent event) {
            event.register(Registries.COMMAND_SUGGESTION_TYPE, helper -> {helper.register(RaisedSuggestionTypes.GROUP, GroupSuggestion.TYPE);});
            event.register(Registries.COMMAND_SUGGESTION_TYPE, helper -> {helper.register(RaisedSuggestionTypes.GROUP_LAYER, GroupLayerSuggestion.TYPE);});
            event.register(Registries.COMMAND_SUGGESTION_TYPE, helper -> {helper.register(RaisedSuggestionTypes.LAYER, LayerSuggestion.TYPE);});
        }

        @SubscribeEvent
        public static void registerArgumentTypes(RegisterEvent event) {
            event.register(Registries.COMMAND_ARGUMENT_TYPE, helper -> helper.register(RaisedArgumentTypes.GROUP, GroupArgument.TYPE));
            event.register(Registries.COMMAND_ARGUMENT_TYPE, helper -> helper.register(RaisedArgumentTypes.LAYER, LayerArgument.TYPE));
            event.register(Registries.COMMAND_ARGUMENT_TYPE, helper -> helper.register(RaisedArgumentTypes.POSITION, PositionArgument.TYPE));
            event.register(Registries.COMMAND_ARGUMENT_TYPE, helper -> helper.register(RaisedArgumentTypes.SELECTION_INDICATOR, SelectionIndicatorArgument.TYPE));
        }

        @SubscribeEvent
        public static void registerConfigScreens(FMLConstructModEvent event) {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((client, screen) -> new SelectScreen(screen)));
        }

        @SubscribeEvent
        public static void registerLayers(FMLClientSetupEvent event) {
            Layers.boostrap();
        }

    }

    public RaisedClient() {}

}