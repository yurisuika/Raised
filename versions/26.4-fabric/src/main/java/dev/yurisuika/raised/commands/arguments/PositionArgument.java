package dev.yurisuika.raised.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.yurisuika.raised.client.gui.layer.Layer;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringRepresentableArgument;

public class PositionArgument extends StringRepresentableArgument<Layer.Position> {

    public static final PositionArgument INSTANCE = new PositionArgument();
    public static final SerializableArgument.Type<PositionArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public PositionArgument() {
        super(Layer.Position.CODEC, Layer.Position::values);
    }

    public static ArgumentType<Layer.Position> position() {
        return INSTANCE.toBrigadier();
    }

    public static Layer.Position getPosition(CommandContext<FabricClientCommandSource> context, String id) {
        return context.getArgument(id, Layer.Position.class);
    }

    @Override
    public Type<? extends StringRepresentableArgument<Layer.Position>> type() {
        return TYPE;
    }

}