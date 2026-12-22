package io.github.chakyl.plentifulponds.registry;


import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import static io.github.chakyl.plentifulponds.PlentifulPonds.loc;


public class DataMapRegistry {
    public static final DataMapType<Item, Integer> BASKET_FUEL = DataMapType.builder(
            loc("basket_fuel"), Registries.ITEM, Codec.INT
    ).synced(Codec.INT, true).build();

    static <T> T getOrDefault(Block block, DataMapType<Block, T> dataMap, T d) {
        T data = block.builtInRegistryHolder().getData(dataMap);
        if(data == null) return d;
        return data;
    }

    static <T> T getOrDefault(Item item, DataMapType<Item, T> dataMap, T d) {
        T data = item.builtInRegistryHolder().getData(dataMap);
        if(data == null) return d;
        return data;
    }

    public static int getFuelCharges(ItemStack stack) {
        Integer data = stack.getItemHolder().getData(BASKET_FUEL);
        if (data == null) return 0;
        return data;
    }
}