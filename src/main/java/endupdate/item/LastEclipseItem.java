package endupdate.item;

import endupdate.Fx;
import endupdate.ModParticles;
import endupdate.entity.BlackHole;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The overpowered one. Right-click: put out a sun where you are looking. */
public class LastEclipseItem extends LoreItem {
	public LastEclipseItem(Properties props) {
		super(props);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			HitResult hit = ProjectileUtil.getHitResultOnViewVector(player, e -> !e.isSpectator() && e.isPickable() && !Fx.friendly(player, e), 48.0);
			Vec3 at = hit.getLocation().add(0, 5.5, 0);
			Fx.line(server, ModParticles.ECLIPSE_EMBER, player.getEyePosition().add(player.getLookAngle()), at, 0.5, 0.1);
			BlackHole.open(server, player, at, 4.2F, 120, 40.0F, 500.0F);
		}
		player.getCooldowns().addCooldown(stack, 400);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.hurtEnemy(stack, target, attacker);
		if (attacker.level() instanceof ServerLevel level) {
			Vec3 c = target.getBoundingBox().getCenter();
			Fx.ring(level, ModParticles.ECLIPSE_EMBER, c, 0.5, 26, 0.35);
			Fx.area(level, c, 3.5, e -> e != target && !Fx.friendly(attacker, e), e -> e.hurtServer(level, level.damageSources().indirectMagic(attacker, attacker), 12.0F));
			attacker.heal(3.0F);
		}
	}
}
