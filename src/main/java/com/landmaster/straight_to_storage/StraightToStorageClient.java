package com.landmaster.straight_to_storage;

import com.landmaster.straight_to_storage.menu.LinkInventoryScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@Mod(value = StraightToStorage.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = StraightToStorage.MODID, value = Dist.CLIENT)
public class StraightToStorageClient {
    public static final KeyMapping LINK_TO_INVENTORY = new KeyMapping(
            "key.straight_to_storage.link_to_inventory",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_COMMA,
            "key.categories.straight_to_storage.straight_to_storage"
    );

    public StraightToStorageClient(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    private static void registerKeyBinds(RegisterKeyMappingsEvent event) {
        event.register(LINK_TO_INVENTORY);
    }

    @SubscribeEvent
    private static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(StraightToStorage.LINK_INVENTORY_MENU.get(), LinkInventoryScreen::new);
    }
}
