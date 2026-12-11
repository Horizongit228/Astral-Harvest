package dev.astralharvest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public final class RootEntity extends BlockEntity {
    public RootEntity(BlockPos pos,BlockState state) { super(AstralHarvest.ROOT_ENTITY.get(),pos,state); }
}
