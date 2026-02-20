package com.landmaster.straight_to_storage.event;

import com.landmaster.straight_to_storage.StraightToStorage;
import com.landmaster.straight_to_storage.StraightToStorageClient;
import com.landmaster.straight_to_storage.network.LinkInventoryPacket;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = StraightToStorage.MODID, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    private static void clientTickPost(ClientTickEvent.Post event) {
        while (StraightToStorageClient.LINK_TO_INVENTORY.consumeClick()) {
            PacketDistributor.sendToServer(new LinkInventoryPacket(LinkInventoryPacket.Operation.OPEN));
        }
    }
}
