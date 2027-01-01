package endupdate.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.TransparentBlock;

public class ClearBlock extends TransparentBlock {
	public static final MapCodec<ClearBlock> CODEC = simpleCodec(ClearBlock::new);

	public ClearBlock(Properties props) {
		super(props);
	}

	@Override
	protected MapCodec<? extends TransparentBlock> codec() {
		return CODEC;
	}
}
