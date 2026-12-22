package io.github.chakyl.plentifulponds.blockentity;

import io.github.chakyl.heliolib.blockentity.TickingBlockEntity;
import io.github.chakyl.heliolib.capabilities.InternalItemHandler;
import io.github.chakyl.heliolib.menu.SimpleDataSlots;
import io.github.chakyl.plentifulponds.PlentifulPonds;
import io.github.chakyl.plentifulponds.registry.ModElements;
import io.github.chakyl.plentifulponds.util.KubeJsUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static io.github.chakyl.plentifulponds.registry.DataMapRegistry.getFuelCharges;

public class FishPondHatcheryBlockEntity extends FishPondBasketBlockEntity {
    public FishPondHatcheryBlockEntity(BlockPos pos, BlockState state) {
        super(ModElements.BlockEntities.FISH_POND_HATCHERY, pos, state);
    }

    @Override
    public int getRangeX() {return PlentifulPonds.CONFIG.hatcheryRangeX.get();}
    @Override
    public int getRangeY() {
        return PlentifulPonds.CONFIG.hatcheryRangeY.get();
    }
    @Override
    public int getRangeZ() {
        return PlentifulPonds.CONFIG.hatcheryRangeZ.get();
    }

}