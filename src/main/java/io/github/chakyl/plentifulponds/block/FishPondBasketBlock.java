package io.github.chakyl.plentifulponds.block;

import com.mojang.serialization.MapCodec;
import io.github.chakyl.heliolib.blockentity.TickingEntityBlock;
import io.github.chakyl.heliolib.menu.MenuUtil;
import io.github.chakyl.plentifulponds.blockentity.FishPondBasketBlockEntity;
import io.github.chakyl.plentifulponds.screen.FishPondBasketMenu;
import io.github.chakyl.plentifulponds.screen.RoeRecyclerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class FishPondBasketBlock extends WaterloggedTransparentBlock implements TickingEntityBlock {
    public static final BooleanProperty UPGRADED = BooleanProperty.create("upgraded");
    public FishPondBasketBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.defaultBlockState().setValue(WATERLOGGED, false).setValue(UPGRADED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(WATERLOGGED, UPGRADED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new FishPondBasketBlockEntity(pPos, pState);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return MenuUtil.openGui(player, pos, FishPondBasketMenu::new);
    }
    @Override
    protected MapCodec<? extends WaterloggedTransparentBlock> codec() {
        return null;
    }
}