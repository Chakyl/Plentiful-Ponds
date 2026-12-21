package io.github.chakyl.plentifulponds.block;

import com.mojang.serialization.MapCodec;
import io.github.chakyl.heliolib.blockentity.TickingEntityBlock;
import io.github.chakyl.heliolib.menu.MenuUtil;
import io.github.chakyl.plentifulponds.registry.ModElements;
import io.github.chakyl.plentifulponds.blockentity.FishPondBlockEntity;
import io.github.chakyl.plentifulponds.screen.FishPondMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

import static io.github.chakyl.plentifulponds.util.KubeJsUtils.getRelevantPlayerStages;

public class FishPondBlock extends HorizontalDirectionalBlock implements TickingEntityBlock {
    public static final BooleanProperty UPGRADED = BooleanProperty.create("upgraded");

    public FishPondBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(UPGRADED, false));
    }


    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, UPGRADED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite()).setValue(UPGRADED, false);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new FishPondBlockEntity(pPos, pState);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return MenuUtil.openGui(player, pos, FishPondMenu::new);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (!level.isClientSide && hand == InteractionHand.MAIN_HAND && entity instanceof FishPondBlockEntity fishPondBlockEntity) {
            if (player.isCrouching() && stack.isEmpty()) {
                ItemStack extractedFish = fishPondBlockEntity.handleFishExtraction(getRelevantPlayerStages((ServerPlayer) player));
                if (!extractedFish.isEmpty()) {
                    player.addItem(extractedFish);
                    player.swing(hand);
                }
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            } if (!stack.isEmpty()) {
                if (!state.getValue(UPGRADED) && stack.is(ModElements.Items.SEA_BISCUIT)) {
                    level.setBlock(pos, state.setValue(UPGRADED, true), 3);
                    return ItemInteractionResult.CONSUME;
                }
                if (fishPondBlockEntity.isQuestActive()) {
                    fishPondBlockEntity.handleQuestSubmission(player, hand, stack);
                    return ItemInteractionResult.CONSUME;
                }
                fishPondBlockEntity.handleFishInsertion(player, hand, stack);
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            Collection<ItemStack> drops = fishPondBlockEntity.getHarvestedDrops(getRelevantPlayerStages((ServerPlayer) player));
            if (drops != null && !drops.isEmpty()) {
                for (ItemStack drop : drops) {
                    Block.popResourceFromFace(level, pos, state.getValue(FACING), drop.copy());
                }
                player.swing(hand);
                level.playSound(null, pos, SoundEvents.CHICKEN_EGG, SoundSource.BLOCKS, 1.0F, 0.9F);
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null;
    }
}