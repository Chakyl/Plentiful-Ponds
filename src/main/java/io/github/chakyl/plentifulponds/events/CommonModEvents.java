package io.github.chakyl.plentifulponds.events;

import io.github.chakyl.plentifulponds.PlentifulPonds;
import io.github.chakyl.plentifulponds.blockentity.FishPondBasketBlockEntity;
import io.github.chakyl.plentifulponds.blockentity.FishPondHatcheryBlockEntity;
import io.github.chakyl.plentifulponds.registry.ModElements;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import static io.github.chakyl.plentifulponds.registry.DataMapRegistry.*;

@EventBusSubscriber(modid = PlentifulPonds.MODID)
public class CommonModEvents {
    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> PlentifulPonds.KUBEJS_INSTALLED = ModList.get().isLoaded("kubejs"));
    }

    @SubscribeEvent
    public static void registerDataMapTypes(RegisterDataMapTypesEvent event) {
        event.register(BASKET_FUEL);
    }

    @SubscribeEvent
    public static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModElements.BlockEntities.ROE_RECYCLER, (be, side) -> be.getInventory());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModElements.BlockEntities.FISH_POND_BASKET, FishPondBasketBlockEntity::getItemHandler);
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModElements.BlockEntities.FISH_POND_HATCHERY, FishPondHatcheryBlockEntity::getItemHandler);
    }
}