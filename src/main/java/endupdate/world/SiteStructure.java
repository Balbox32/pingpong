package endupdate.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** One big building, set down only where an island is wide and level enough to carry it. */
public class SiteStructure extends Structure {
	public static final MapCodec<SiteStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			settingsCodec(i),
			Identifier.CODEC.fieldOf("template").forGetter(s -> s.template),
			Codec.INT.optionalFieldOf("offset", 0).forGetter(s -> s.offset),
			Codec.INT.optionalFieldOf("max_slope", 9).forGetter(s -> s.maxSlope)
	).apply(i, SiteStructure::new));

	private final Identifier template;
	private final int offset;
	private final int maxSlope;

	public SiteStructure(StructureSettings settings, Identifier template, int offset, int maxSlope) {
		super(settings);
		this.template = template;
		this.offset = offset;
		this.maxSlope = maxSlope;
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
		Vec3i size = ctx.structureTemplateManager().getOrCreate(this.template).getSize();
		int rx = Math.max(3, (int) (Math.max(size.getX(), size.getZ()) * 0.38));
		int[] best = null;
		for (int[] o : TRIES) { // look around for the flattest shelf within reach of this chunk
			int[] spot = this.survey(ctx, ctx.chunkPos().getMiddleBlockX() + o[0], ctx.chunkPos().getMiddleBlockZ() + o[1], rx);
			if (spot != null && (best == null || spot[3] < best[3])) {
				best = spot;
				if (spot[3] <= this.maxSlope / 2) {
					break;
				}
			}
		}
		if (best == null) {
			return Optional.empty();
		}
		int x = best[0];
		int y = best[2] + 1 + this.offset;
		int z = best[1];
		Rotation rot = Rotation.getRandom(ctx.random());
		BlockPos pos = new BlockPos(x - size.getX() / 2, y, z - size.getZ() / 2);
		BlockPos pivot = new BlockPos(size.getX() / 2, 0, size.getZ() / 2);
		return Optional.of(new GenerationStub(new BlockPos(x, y, z), b -> b.addPiece(new Piece(ctx.structureTemplateManager(), this.template, pos, rot, pivot))));
	}

	private static final int[][] TRIES = {{0, 0}, {32, 0}, {-32, 0}, {0, 32}, {0, -32}, {32, 32}, {-32, 32}, {32, -32}, {-32, -32}};

	/** x, z, average ground, slope; or null when this spot hangs over the void, is too steep or is the wrong biome. */
	private int[] survey(GenerationContext ctx, int x, int z, int rx) {
		int floor = ctx.heightAccessor().getMinY() + 30;
		int mid = height(ctx, x, z);
		if (mid < floor || !ctx.validBiome().test(ctx.biomeSource().getNoiseBiome(x >> 2, mid >> 2, z >> 2, ctx.randomState().sampler()))) {
			return null;
		}
		int min = mid;
		int max = mid;
		int sum = mid;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx != 0 || dz != 0) {
					int h = height(ctx, x + dx * rx, z + dz * rx);
					min = Math.min(min, h);
					max = Math.max(max, h);
					sum += h;
					if (min < floor || max - min > this.maxSlope) {
						return null;
					}
				}
			}
		}
		return new int[] {x, z, Math.round(sum / 9.0F), max - min};
	}

	private static int height(GenerationContext ctx, int x, int z) {
		return ctx.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
	}

	@Override
	public StructureType<?> type() {
		return ModWorld.SITE;
	}

	public static class Piece extends TemplateStructurePiece {
		public Piece(StructureTemplateManager manager, Identifier template, BlockPos pos, Rotation rot, BlockPos pivot) {
			super(ModWorld.SITE_PIECE, 0, manager, template, template.toString(), settings(rot, pivot), pos);
		}

		public Piece(StructureTemplateManager manager, CompoundTag tag) {
			super(ModWorld.SITE_PIECE, tag, manager, id -> settings(Rotation.values()[tag.getIntOr("Turn", 0) & 3], new BlockPos(tag.getIntOr("PX", 0), 0, tag.getIntOr("PZ", 0))));
		}

		private static StructurePlaceSettings settings(Rotation rot, BlockPos pivot) {
			return new StructurePlaceSettings().setRotation(rot).setRotationPivot(pivot).setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING).setFinalizeEntities(true);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
			super.addAdditionalSaveData(ctx, tag);
			tag.putInt("Turn", this.placeSettings.getRotation().ordinal());
			tag.putInt("PX", this.placeSettings.getRotationPivot().getX());
			tag.putInt("PZ", this.placeSettings.getRotationPivot().getZ());
		}

		@Override
		protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
		}
	}
}
