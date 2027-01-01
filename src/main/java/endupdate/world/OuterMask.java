package endupdate.world;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/** 0 around the dragon's island, 1 out past the gateways. Keeps the new terrain away from the vanilla fight. */
public record OuterMask() implements DensityFunction.SimpleFunction {
	public static final OuterMask INSTANCE = new OuterMask();
	public static final KeyDispatchDataCodec<OuterMask> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

	@Override
	public double compute(FunctionContext ctx) {
		double d = Math.sqrt((double) ctx.blockX() * ctx.blockX() + (double) ctx.blockZ() * ctx.blockZ());
		return Mth.clamp((d - 880.0) / 120.0, 0.0, 1.0);
	}

	@Override
	public double minValue() {
		return 0.0;
	}

	@Override
	public double maxValue() {
		return 1.0;
	}

	@Override
	public KeyDispatchDataCodec<? extends DensityFunction> codec() {
		return CODEC;
	}
}
