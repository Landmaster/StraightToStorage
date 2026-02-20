package com.landmaster.straight_to_storage;

import com.landmaster.straight_to_storage.menu.LinkInventoryMenu;
import com.landmaster.straight_to_storage.network.LinkInventoryPacket;
import com.landmaster.straight_to_storage.util.TargetInventory;
import com.landmaster.straight_to_storage.util.StraightToStorageEffect;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.function.Supplier;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(StraightToStorage.MODID)
@EventBusSubscriber
public class StraightToStorage {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "straight_to_storage";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(
            Registries.DATA_COMPONENT_TYPE, MODID
    );
    public static final DeferredRegister.DataComponents ENCHANTMENT_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(
            Registries.MENU, MODID
    );

    public static final Supplier<DataComponentType<TargetInventory>> DESTINATION_CHEST = DATA_COMPONENTS.registerComponentType(
            "destination_chest",
            builder -> builder.persistent(TargetInventory.CODEC).networkSynchronized(TargetInventory.STREAM_CODEC)
    );
    public static final Supplier<DataComponentType<Boolean>> EFFECT_ENABLED = DATA_COMPONENTS.registerComponentType(
            "effect_enabled",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
    );
    public static final Supplier<DataComponentType<StraightToStorageEffect>> STRAIGHT_TO_STORAGE_EFFECT = ENCHANTMENT_COMPONENT_TYPES.registerComponentType(
            "straight_to_storage", builder -> builder.persistent(StraightToStorageEffect.CODEC)
    );
    public static final Supplier<MenuType<LinkInventoryMenu>> LINK_INVENTORY_MENU = MENU_TYPES.register(
            "link_inventory", () -> new MenuType<>(LinkInventoryMenu::new, FeatureFlags.DEFAULT_FLAGS)
    );

    public StraightToStorage(IEventBus modEventBus, ModContainer modContainer) {
        DATA_COMPONENTS.register(modEventBus);
        ENCHANTMENT_COMPONENT_TYPES.register(modEventBus);
        MENU_TYPES.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    @SubscribeEvent
    private static void registerPacketHandlers(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(LinkInventoryPacket.TYPE, LinkInventoryPacket.STREAM_CODEC, LinkInventoryPacket::handle);
    }
}
