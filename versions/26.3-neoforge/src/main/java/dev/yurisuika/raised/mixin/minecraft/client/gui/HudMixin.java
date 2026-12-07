package dev.yurisuika.raised.mixin.minecraft.client.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.yurisuika.raised.Raised;
import dev.yurisuika.raised.client.gui.layer.Layer;
import dev.yurisuika.raised.client.gui.layer.Layers;
import dev.yurisuika.raised.config.Config;
import dev.yurisuika.raised.option.Settings;
import dev.yurisuika.raised.util.Pack;
import dev.yurisuika.raised.util.Translate;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value = Hud.class, priority = -999999999)
public abstract class HudMixin {

    @Shadow
    protected abstract Player getCameraPlayer();

    /**
     * Replaces the hotbar selection with a new square asset found under the {@code raised} namespace.
     */
    @ModifyArg(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 1), index = 1)
    private Identifier replaceHotbarSelectorIdentifier(Identifier sprite) {
        if (Config.getOptions().getSettings().getSelectionIndicator() == Settings.SelectionIndicator.REPLACE || (Config.getOptions().getSettings().getSelectionIndicator() == Settings.SelectionIndicator.AUTO && Pack.getPack())) {
            return Identifier.fromNamespaceAndPath(Raised.MOD_ID, "hud/hotbar_selection");
        } else {
            return sprite;
        }
    }

    @ModifyArg(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 1), index = 5)
    private int replaceHotbarSelectorHeight(int height) {
        if (Config.getOptions().getSettings().getSelectionIndicator() == Settings.SelectionIndicator.REPLACE || (Config.getOptions().getSettings().getSelectionIndicator() == Settings.SelectionIndicator.AUTO && Pack.getPack())) {
            return 24;
        } else {
            return height;
        }
    }

    /**
     * Draws a vertically mirrored row taken from the top of the asset below the unmodified selector.
     */
    @WrapOperation(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 1))
    private void patchHotbarSelector(GuiGraphicsExtractor guiGraphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, Operation<Void> operation) {
        operation.call(guiGraphics, pipeline, sprite, x, y, width, height);
        if (Config.getOptions().getSettings().getSelectionIndicator() == Settings.SelectionIndicator.PATCH  || (Config.getOptions().getSettings().getSelectionIndicator() == Settings.SelectionIndicator.AUTO && !Pack.getPack())) {
            Player player = getCameraPlayer();
            if (player == null) return;

            int selectedSlot = player.getInventory().getSelectedSlot();
            x = (guiGraphics.guiWidth() / 2) - 92 + selectedSlot * 20;
            y = guiGraphics.guiHeight();
            ((GuiGraphicsExtractorInvoker) guiGraphics).invokeInnerBlit(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("textures/gui/sprites/hud/hotbar_selection.png"), x, x + 24, y, y + 1, 0, 1, 1 / 23.0F, 0, -1);
        }
    }

    /**
     * Moves layers injected at the head of the main render method for {@link Layer} key "minecraft:unknown".
     */
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void startRenderHeadTranslate(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Translate.start(guiGraphics.pose(), Layers.UNKNOWN);
    }

    /**
     * Moves layers injected at the tail of the main render method for {@link Layer} key "minecraft:unknown".
     */
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void startRenderTailTranslate(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Translate.start(guiGraphics.pose(), Layers.UNKNOWN);
    }

    @Mixin(value = Hud.class, priority = 999999999)
    public abstract static class Last {

        /**
         * Moves layers injected at the head of the main render method for {@link Layer} key "minecraft:unknown".
         */
        @Inject(method = "extractRenderState", at = @At("HEAD"))
        private void endRenderHeadTranslate(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
            Translate.end(guiGraphics.pose(), Layers.UNKNOWN);
        }

        /**
         * Moves layers injected at the tail of the main render method for {@link Layer} key "minecraft:unknown".
         */
        @Inject(method = "extractRenderState", at = @At("TAIL"))
        private void endRenderTailTranslate(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
            Translate.end(guiGraphics.pose(), Layers.UNKNOWN);
        }

    }

    /**
     * Moves the subtitles deferred by NeoForge for {@link Layer} key "minecraft:subtitles".
     */
    @Inject(method = "lambda$extractSubtitleOverlay$0(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/SubtitleOverlay;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"), locals = LocalCapture.CAPTURE_FAILHARD)
    private void startDeferredSubtitlesTranslate(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        Translate.start(guiGraphics.pose(), Layers.CLOSED_CAPTIONS);
    }

    @Inject(method = "lambda$extractSubtitleOverlay$0(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/SubtitleOverlay;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
    private void endDeferredSubtitlesTranslate(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        Translate.end(guiGraphics.pose(), Layers.CLOSED_CAPTIONS);
    }

}