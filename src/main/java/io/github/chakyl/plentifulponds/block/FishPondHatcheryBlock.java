package io.github.chakyl.plentifulponds.block;

import com.mojang.serialization.MapCodec;
import io.github.chakyl.heliolib.blockentity.TickingEntityBlock;
import io.github.chakyl.heliolib.menu.MenuUtil;
import io.github.chakyl.plentifulponds.blockentity.FishPondBasketBlockEntity;
import io.github.chakyl.plentifulponds.blockentity.FishPondHatcheryBlockEntity;
import io.github.chakyl.plentifulponds.screen.FishPondBasketMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

public class FishPondHatcheryBlock extends FishPondBasketBlock {
    public FishPondHatcheryBlock(Properties props) {
        super(props);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new FishPondHatcheryBlockEntity(pPos, pState);
    }
}