package endupdate.item;

import endupdate.Fx;
import endupdate.ModParticles;
import endupdate.ModSounds;
import endupdate.entity.BlackHole;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Right-click: drop a small singularity. Falling swings send out a shockwave. */
public class GravitonMaulItem extends LoreItem {
	public GravitonMaulItem(Properties props) {
		super(props);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			HitResult hit = ProjectileUtil.getHitResultOnViewVector(player, e -> !e.isSpectator() && e.isPickable() && !Fx.friendly(player, e), 24.0);
			BlackHole.open(server, player, hit.getLocation().add(0, 1.8, 0), 1.25F, 62, 4.0F, 18.0F);
			stack.hurtAndBreak(3, player, hand);
		}
		player.getCooldowns().addCooldown(stack, 130);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.hurtEnemy(stack, target, attacker);
		if (attacker.level() instanceof ServerLevel level && attacker.fallDistance > 2.0) {
			double fall = Math.min(attacker.fallDistance, 24.0);
			Vec3 c = target.position();
			float dmg = (float) (6 + fall * 1.5);
			Fx.area(level, c, 5.0, e -> !Fx.friendly(attacker, e), e -> {
				e.invulnerableTime = 0;
				e.hurtServer(level, attacker instanceof Player p ? level.damageSources().playerAttack(p) : level.damageSources().mobAttack(attacker), e == target ? dmg : dmg * 0.6F);
				Vec3 p = e.position().subtract(c).normalize();
				e.push(p.x * 0.8, 0.7, p.z * 0.8);
				e.hurtMarked = true;
			});
			Vec3 v = attacker.getDeltaMovement();
			attacker.setDeltaMovement(v.x, 0.75, v.z);
			attacker.hurtMarked = true;
			attacker.resetFallDistance();
			Fx.ring(level, ModParticles.RIFT, c.add(0, 0.2, 0), 0.6, 60, 0.7);
			Fx.burst(level, ModParticles.STAR_SPARK, c.add(0, 0.5, 0), 30, 0.4);
			level.playSound(null, target.blockPosition(), ModSounds.STAR_IMPACT, SoundSource.PLAYERS, 1.6F, 0.7F);
		}
	}
}
