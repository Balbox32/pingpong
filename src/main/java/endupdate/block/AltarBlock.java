package endupdate.block;

import com.mojang.serialization.MapCodec;
import endupdate.ModEntities;
import endupdate.ModItems;
import endupdate.ModParticles;
import endupdate.ModSounds;
import endupdate.entity.Astronomer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** The heart of the observatory. A Celestial Key wakes the Last Astronomer. */
public class AltarBlock extends Block {
	public static final MapCodec<AltarBlock> CODEC = simpleCodec(AltarBlock::new);

	public AltarBlock(Properties props) {
		super(props);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(ModItems.CELESTIAL_KEY)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!(level instanceof ServerLevel server)) {
			return InteractionResult.SUCCESS;
		}
		if (server.getDifficulty() == Difficulty.PEACEFUL) {
			player.displayClientMessage(Component.translatable("message.endupdate.peaceful"), true);
			return InteractionResult.CONSUME;
		}
		if (!server.getEntitiesOfClass(Astronomer.class, new AABB(pos).inflate(80.0)).isEmpty()) {
			player.displayClientMessage(Component.translatable("message.endupdate.awake"), true);
			return InteractionResult.CONSUME;
		}
		Astronomer boss = ModEntities.ASTRONOMER.create(server, EntitySpawnReason.TRIGGERED);
		if (boss != null) {
			boss.beginArrival(pos);
			server.addFreshEntity(boss);
			stack.consume(1, player);
			server.playSound(null, pos, ModSounds.ASTRONOMER_VOICE, SoundSource.HOSTILE, 4.0F, 0.8F);
			for (int i = 0; i < 90; i++) {
				double a = i * 0.35;
				double r = 0.6 + i * 0.07;
				server.sendParticles(ModParticles.STAR_SPARK, pos.getX() + 0.5 + Math.cos(a) * r, pos.getY() + 1.0 + i * 0.09, pos.getZ() + 0.5 + Math.sin(a) * r, 1, 0, 0, 0, 0);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide()) {
			player.displayClientMessage(Component.translatable("message.endupdate.altar"), true);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		double a = random.nextDouble() * Math.PI * 2;
		level.addParticle(ModParticles.STAR_SPARK, pos.getX() + 0.5 + Math.cos(a) * 1.3, pos.getY() + 0.6 + random.nextDouble(), pos.getZ() + 0.5 + Math.sin(a) * 1.3, -Math.cos(a) * 0.03, 0.04, -Math.sin(a) * 0.03);
	}
}
