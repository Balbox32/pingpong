package endupdate.item;

import endupdate.ModSounds;
import endupdate.entity.StarBolt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Draws light instead of arrows. A full draw splits into three hunting colors. */
public class PrismBowItem extends LoreItem {
	public PrismBowItem(Properties props) {
		super(props);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 72000;
	}

	@Override
	public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int left) {
		float power = BowItem.getPowerForTime(this.getUseDuration(stack, user) - left);
		if (power < 0.2F) {
			return false;
		}
		if (level instanceof ServerLevel server) {
			Vec3 dir = user.getLookAngle();
			Vec3 from = user.getEyePosition().add(dir.scale(0.6)).add(0, -0.15, 0);
			boolean full = power >= 1.0F;
			for (int i = full ? -1 : 0; i <= (full ? 1 : 0); i++) {
				StarBolt.shoot(server, user, from, dir.yRot(i * 0.1F).scale(0.9 + power * 1.3), 4.0F + power * 7.0F, full ? i + 1 : 2, full);
			}
			server.playSound(null, user.blockPosition(), ModSounds.PRISM_SHOT, SoundSource.PLAYERS, 1.0F, 0.8F + power * 0.4F);
			stack.hurtAndBreak(1, user, user.getUsedItemHand());
		}
		return true;
	}
}
