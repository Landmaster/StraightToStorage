package com.landmaster.straight_to_storage.network;

import com.landmaster.straight_to_storage.StraightToStorage;
import com.landmaster.straight_to_storage.util.StraightToStorageEffect;
import com.landmaster.straight_to_storage.util.TargetInventory;
import com.landmaster.straight_to_storage.util.Util;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nonnull;

public class LinkInventoryPacket implements CustomPacketPayload {
    public static final Type<LinkInventoryPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            StraightToStorage.MODID, "link_inventory"
    ));

    public static final LinkInventoryPacket INSTANCE = new LinkInventoryPacket();

    public static final StreamCodec<ByteBuf, LinkInventoryPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private LinkInventoryPacket() {}

    public void handle(IPayloadContext ctx) {
        var player = ctx.player();
        var level = player.level();

        var hitResult = player.pick(player.blockInteractionRange(), 1.0f, false);
        if (hitResult instanceof BlockHitResult blockHitResult) {
            var cap = level.getCapability(Capabilities.ItemHandler.BLOCK, blockHitResult.getBlockPos(), blockHitResult.getDirection());

            if (cap != null) {
                for (var hand: InteractionHand.values()) {
                    var stack = player.getItemInHand(hand);

                    if (Util.getEffectMagnitude(stack) != StraightToStorageEffect.Magnitude.NONE) {
                        var target = new TargetInventory(
                                blockHitResult.getBlockPos(), blockHitResult.getDirection(), level.dimension()
                        );
                        stack.set(StraightToStorage.DESTINATION_CHEST.get(), target);
                        player.displayClientMessage(
                                Component.translatable("message.straight_to_storage.linked", target.toComponent()), false);
                        break;
                    }
                }
            }
        }
    }

    @Override
    @Nonnull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
