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

import static io.github.chakyl.plentifulponds.registry.DataMapRegistry.BASKET_FUEL;

public class FishPondBasketMenu extends BlockEntityMenu<FishPondBasketBlockEntity> {

    public FishPondBasketMenu(int id, Inventory pInv, BlockPos pos) {
        super(ModElements.Menus.FISH_POND_BASKET, id, pInv, pos);
        FishPondBasketBlockEntity.FishPondBasketItemHandler inv = this.tile.getInventory();
        FishPondBasketBlockEntity.FishPondBasketFuelHandler fuel = this.tile.getFuel();
        this.addSlot(new FilteredSlot(fuel, 0, 26, 34, s -> s.getItemHolder().getData(BASKET_FUEL) != null));


        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                this.addSlot(new FilteredSlot(inv, (1 + y * 3 + x) - 1, 98 + x * 18, 15 + y * 18, s -> false));
            }
        }
        int playerInvStart = this.slots.size();
        this.addPlayerSlots(pInv, 8, 84);
        this.mover.registerRule((stack, slot) -> slot == 0, playerInvStart, this.slots.size());
        this.mover.registerRule((stack, slot) -> stack.getItemHolder().getData(BASKET_FUEL) != null, 0, 1);
        this.mover.registerRule((stack, slot) -> slot < 9, playerInvStart, this.slots.size());
        this.registerInvShuffleRules();
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return pPlayer.level().getBlockState(this.pos).is(ModElements.Blocks.FISH_POND_BASKET);

    }

}