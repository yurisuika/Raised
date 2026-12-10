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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Raised.MOD_ID, dist = Dist.CLIENT)
public class RaisedClient {

    @EventBusSubscriber(modid = Raised.MOD_ID, value = Dist.CLIENT)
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

    }

    @EventBusSubscriber(modid = Raised.MOD_ID, value = Dist.CLIENT)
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
        public static void registerGuiEvents(FMLClientSetupEvent event) {
            NeoForge.EVENT_BUS.register(new Layers.Curated());
        }

        @SubscribeEvent
        public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(RaisedOptions.OPTIONS);
        }

        @SubscribeEvent
        public static void registerConfigScreens(FMLConstructModEvent event) {
            ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> (modContainer, screen) -> new SelectScreen(screen));
        }

        @SubscribeEvent
        public static void registerLayers(FMLClientSetupEvent event) {
            Layers.boostrap();
        }

    }

    public RaisedClient() {}

}