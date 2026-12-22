package io.github.chakyl.plentifulponds.blockentity;

import io.github.chakyl.heliolib.blockentity.TickingBlockEntity;
import io.github.chakyl.heliolib.capabilities.InternalItemHandler;
import io.github.chakyl.heliolib.menu.SimpleDataSlots;
import io.github.chakyl.plentifulponds.PlentifulConfig;
import io.github.chakyl.plentifulponds.PlentifulPonds;
import io.github.chakyl.plentifulponds.registry.DataMapRegistry;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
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

public class FishPondBasketBlockEntity extends BlockEntity implements TickingBlockEntity, SimpleDataSlots.IDataAutoRegister {
    protected final FishPondBasketItemHandler inventory = new FishPondBasketItemHandler();
    protected final FishPondBasketFuelHandler fuel = new FishPondBasketFuelHandler();
    List<String> upgrades = List.of();
    public UUID player;
    int index = 0;
    public int charges = 0;
    public int maxCharges = 0;
    protected final SimpleDataSlots data = new SimpleDataSlots();

    public FishPondBasketBlockEntity(BlockPos pos, BlockState state) {
        this(ModElements.BlockEntities.FISH_POND_BASKET, pos, state);
    }

    public FishPondBasketBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int getRangeX() {
        return PlentifulPonds.CONFIG.basketRangeX.get();
    }

    public int getRangeY() {
        return PlentifulPonds.CONFIG.basketRangeY.get();
    }

    public int getRangeZ() {
        return PlentifulPonds.CONFIG.basketRangeZ.get();
    }

    @Override
    public void serverTick(Level level, BlockPos pos, BlockState state) {
        int rangeX = getRangeX();
        int rangeY = getRangeY();
        int rangeZ = getRangeZ();
        int sizeX = rangeX * 2 + 1;
        int sizeZ = rangeZ * 2 + 1;
        index = (index + 1) % (sizeX * sizeZ * (rangeY * 2 + 1));

        BlockPos bp = pos.offset(index % sizeX - rangeX, index / (sizeX * sizeZ) - rangeY, index / sizeX % sizeZ - rangeZ);

        if (!hasCharge()) return;
        if (!level.isLoaded(bp)) return;

        if (!(level.getBlockEntity(bp) instanceof FishPondBlockEntity pondBlockEntity)) return;

        refreshUpgrades((ServerLevel) level);

        if (pondBlockEntity.hasOutput()) harvest(pondBlockEntity);

    }

    private boolean hasCharge() {
        return charges > 0 || getFuelCharges(fuel.getStackInSlot(0)) > 0;
    }

    private void useCharge() {

        if (charges <= 0) {
            charges = getFuelCharges(fuel.getStackInSlot(0));
            maxCharges = charges;
            fuel.extractItem(0, 1, false);
        }

        charges--;
        setChanged();
    }

    private boolean canFit(List<ItemStack> results) {
        ItemStackHandler copy = new ItemStackHandler(inventory.getSlots());

        for (int i = 0; i < inventory.getSlots(); i++)
            copy.setStackInSlot(i, inventory.getStackInSlot(i).copy());

        for (ItemStack stack : results)
            if (!ItemHandlerHelper.insertItemStacked(copy, stack.copy(), false).isEmpty())
                return false;

        return true;
    }

    private void harvest(FishPondBlockEntity pondBlockEntity) {
        List<ItemStack> results = pondBlockEntity.getHarvestedDrops(upgrades);
        if (!canFit(results)) return;

        for (ItemStack stack : results)
            ItemHandlerHelper.insertItemStacked(inventory, stack, false);

        useCharge();
    }

    public void refreshUpgrades(ServerLevel level) {
        if (player == null) return;

        Player owner = level.getPlayerByUUID(player);
        if (owner == null) return;

        upgrades = List.copyOf(KubeJsUtils.getRelevantPlayerStages((ServerPlayer) owner));
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider regs) {
        super.saveAdditional(tag, regs);
        tag.put("inventory", this.inventory.serializeNBT(regs));
        tag.put("fuel", this.fuel.serializeNBT(regs));
        if (this.player != null) {
            tag.putUUID("player", this.player);
        }
        tag.putInt("index", this.index);
        tag.putInt("charges", this.charges);
        tag.putInt("max_charges", this.maxCharges);

        if (!this.upgrades.isEmpty()) {
            ListTag upgradesTag = new ListTag();
            for (String upgrade : this.upgrades) {
                upgradesTag.add(StringTag.valueOf(upgrade));
            }
            tag.put("upgrades", upgradesTag);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider regs) {
        super.loadAdditional(tag, regs);
        this.inventory.deserializeNBT(regs, tag.getCompound("inventory"));
        this.fuel.deserializeNBT(regs, tag.getCompound("fuel"));

        this.player = tag.hasUUID("player") ? tag.getUUID("player") : null;
        this.index = tag.getInt("index");
        this.charges = tag.getInt("charges");
        this.maxCharges = tag.getInt("max_charges");

        if (tag.contains("upgrades", Tag.TAG_LIST)) {
            ListTag upgradesTag = tag.getList("upgrades", Tag.TAG_STRING);
            List<String> loaded = new ArrayList<>(upgradesTag.size());
            for (int i = 0; i < upgradesTag.size(); i++) {
                loaded.add(upgradesTag.getString(i));
            }
            this.upgrades = List.copyOf(loaded);
        } else {
            this.upgrades = List.of();
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    public FishPondBasketItemHandler getInventory() {
        return this.inventory;
    }

    public FishPondBasketFuelHandler getFuel() {
        return this.fuel;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void registerSlots(Consumer<DataSlot> consumer) {
        this.data.register(consumer);
    }

    public class FishPondBasketItemHandler extends InternalItemHandler {

        public FishPondBasketItemHandler() {
            super(9);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return super.extractItem(slot, amount, simulate);
        }

        @Override
        protected void onContentsChanged(int slot) {
            FishPondBasketBlockEntity.this.setChanged();
        }

        public NonNullList<ItemStack> getItems() {
            return this.stacks;
        }
    }

    public class FishPondBasketFuelHandler extends InternalItemHandler {

        public FishPondBasketFuelHandler() {
            super(1);
        }
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return getFuelCharges(stack) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    }


    public @Nullable IItemHandler getItemHandler(@Nullable Direction side) {
        if (side == null) return null;
        if (side == Direction.DOWN) return inventory;
        return fuel;
    }
}