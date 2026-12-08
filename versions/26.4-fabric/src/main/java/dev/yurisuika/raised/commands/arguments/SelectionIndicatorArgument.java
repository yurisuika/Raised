package dev.yurisuika.raised.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.yurisuika.raised.option.Settings;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringRepresentableArgument;

public class SelectionIndicatorArgument extends StringRepresentableArgument<Settings.SelectionIndicator> {

    public static final SelectionIndicatorArgument INSTANCE = new SelectionIndicatorArgument();
    public static final SerializableArgument.Type<SelectionIndicatorArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public SelectionIndicatorArgument() {
        super(Settings.SelectionIndicator.CODEC, Settings.SelectionIndicator::values);
    }

    public static ArgumentType<Settings.SelectionIndicator> selectionIndicator() {
        return INSTANCE.toBrigadier();
    }

    public static Settings.SelectionIndicator getSelectionIndicator(CommandContext<FabricClientCommandSource> context, String id) {
        return context.getArgument(id, Settings.SelectionIndicator.class);
    }

    @Override
    public Type<? extends StringRepresentableArgument<Settings.SelectionIndicator>> type() {
        return TYPE;
    }

}