package io.github.chakyl.plentifulponds.screen;


import io.github.chakyl.heliolib.menu.BlockEntityMenu;
import io.github.chakyl.heliolib.menu.FilteredSlot;
import io.github.chakyl.plentifulponds.blockentity.FishPondBasketBlockEntity;
import io.github.chakyl.plentifulponds.blockentity.RoeRecyclerBlockEntity;
import io.github.chakyl.plentifulponds.item.RoeItem;
import io.github.chakyl.plentifulponds.registry.ModElements;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class FishPondBasketMenu extends BlockEntityMenu<FishPondBasketBlockEntity> {

    public FishPondBasketMenu(int id, Inventory pInv, BlockPos pos) {
        super(ModElements.Menus.ROE_RECYCLER, id, pInv, pos);
        FishPondBasketBlockEntity.FishPondBasketItemHandler inv = this.tile.getInventory();
        FishPondBasketBlockEntity.FishPondBasketFuelHandler fuel = this.tile.getFuel();
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                this.addSlot(new FilteredSlot(inv, 1 + y * 3 + x, 98 + x * 18, 15 + y * 18, s -> false));
            }
        }
        this.addPlayerSlots(pInv, 8, 84);
        this.mover.registerRule((stack, slot) -> slot == 0, 9, this.slots.size());
        this.mover.registerRule((stack, slot) -> stack.getItem() instanceof RoeItem, 0, 1);
        this.mover.registerRule((stack, slot) -> slot < 9, 9, this.slots.size());
        this.registerInvShuffleRules();
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return pPlayer.level().getBlockState(this.pos).is(ModElements.Blocks.ROE_RECYCLER);

    }

}