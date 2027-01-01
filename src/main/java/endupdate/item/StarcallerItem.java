package endupdate.item;

import endupdate.Fx;
import endupdate.ModParticles;
import endupdate.ModSounds;
import endupdate.entity.FallingStar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Right-click: point at something, and five stars agree with you. */
public class StarcallerItem extends LoreItem {
	public StarcallerItem(Properties props) {
		super(props);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			HitResult hit = ProjectileUtil.getHitResultOnViewVector(player, e -> !e.isSpectator() && e.isPickable() && !Fx.friendly(player, e), 72.0);
			Vec3 at = hit.getLocation();
			for (int i = 0; i < 5; i++) {
				double a = i * 2.4;
				double r = i == 0 ? 0 : 1.6 + i * 0.55;
				FallingStar.call(server, player, at.add(Math.cos(a) * r, 0, Math.sin(a) * r), 26, 1.7, 15.0F, i * 4);
			}
			Fx.ring(server, ModParticles.STAR_SPARK, at.add(0, 0.2, 0), 3.4, 44, -0.08);
			Fx.burst(server, ModParticles.STAR_SPARK, player.getEyePosition().add(player.getLookAngle().scale(1.2)), 14, 0.1);
			server.playSound(null, player.blockPosition(), ModSounds.STAR_CALL, SoundSource.PLAYERS, 1.4F, 1.0F);
			stack.hurtAndBreak(2, player, hand);
		}
		player.getCooldowns().addCooldown(stack, 50);
		return InteractionResult.SUCCESS;
	}
}
