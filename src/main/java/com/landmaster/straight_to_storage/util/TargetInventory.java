package com.landmaster.straight_to_storage.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;

public record TargetInventory(BlockPos pos, Direction direction, ResourceKey<Level> dimension) {
    public static final Codec<TargetInventory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(TargetInventory::pos),
            Direction.CODEC.fieldOf("direction").forGetter(TargetInventory::direction),
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(TargetInventory::dimension)
    ).apply(instance, TargetInventory::new));

    public static final StreamCodec<ByteBuf, TargetInventory> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TargetInventory::pos,
            Direction.STREAM_CODEC, TargetInventory::direction,
            ResourceKey.streamCodec(Registries.DIMENSION), TargetInventory::dimension,
            TargetInventory::new
    );

    public Component toComponent() {
        return Component.literal(String.format("[%s] %s %s", pos.toShortString(), direction, dimension.location()));
    }

    public @Nullable IItemHandler itemHandler(MinecraftServer server) {
        var level = server.getLevel(dimension);
        if (level == null) return null;
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, direction);
    }
}
