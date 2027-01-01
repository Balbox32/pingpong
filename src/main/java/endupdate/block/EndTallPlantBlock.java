package endupdate.block;

import com.mojang.serialization.MapCodec;
import endupdate.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;

public class EndTallPlantBlock extends DoublePlantBlock {
	public static final MapCodec<EndTallPlantBlock> CODEC = simpleCodec(EndTallPlantBlock::new);

	public EndTallPlantBlock(Properties props) {
		super(props);
	}

	@Override
	public MapCodec<? extends DoublePlantBlock> codec() {
		return CODEC;
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return state.is(ModBlocks.PLANT_GROUND);
	}
}
