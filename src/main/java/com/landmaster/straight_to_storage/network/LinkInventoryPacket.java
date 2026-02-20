package com.landmaster.straight_to_storage.network;

import com.landmaster.straight_to_storage.StraightToStorage;
import com.landmaster.straight_to_storage.menu.LinkInventoryMenu;
import com.landmaster.straight_to_storage.util.TargetInventory;
import com.landmaster.straight_to_storage.util.Util;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nonnull;

public record LinkInventoryPacket(Operation operation) implements CustomPacketPayload {
    public enum Operation {
        OPEN, LINK, TOGGLE
    }

    public static final Type<LinkInventoryPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            StraightToStorage.MODID, "link_inventory"
    ));

    public static final StreamCodec<FriendlyByteBuf, LinkInventoryPacket> STREAM_CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(Operation.class), LinkInventoryPacket::operation,
            LinkInventoryPacket::new
    );

    public void handle(IPayloadContext ctx) {
        var player = ctx.player();
        var level = player.level();

        switch (operation) {
            case OPEN -> player.openMenu(new SimpleMenuProvider(LinkInventoryMenu::new, Component.translatable("gui.straight_to_storage.storage_linking")));
            case LINK -> {
                var hitResult = player.pick(player.blockInteractionRange(), 1.0f, false);
                if (hitResult instanceof BlockHitResult blockHitResult) {
                    var cap = level.getCapability(Capabilities.ItemHandler.BLOCK, blockHitResult.getBlockPos(), blockHitResult.getDirection());

                    if (cap != null) {
                        Util.getStackWithEffect(player).ifPresent(stack -> {
                            var target = new TargetInventory(
                                    blockHitResult.getBlockPos(), blockHitResult.getDirection(), level.dimension()
                            );
                            stack.set(StraightToStorage.DESTINATION_CHEST.get(), target);
                            player.displayClientMessage(
                                    Component.translatable("message.straight_to_storage.linked", target.toComponent()), false);
                        });
                    }
                }
            }
            case TOGGLE -> {
                Util.getStackWithEffect(player).ifPresent(
                    stack -> stack.update(StraightToStorage.EFFECT_ENABLED, true, v -> !v)
                );
                player.inventoryMenu.broadcastChanges();
            }
        }
    }

    @Override
    @Nonnull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
