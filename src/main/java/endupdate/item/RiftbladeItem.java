package endupdate.item;

import endupdate.Fx;
import endupdate.ModParticles;
import endupdate.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Right-click: step through the rift and cut everything you pass. */
public class RiftbladeItem extends LoreItem {
	private static final double REACH = 11.0;

	public RiftbladeItem(Properties props) {
		super(props);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			Vec3 from = player.getEyePosition();
			Vec3 dir = player.getLookAngle();
			BlockHitResult hit = level.clip(new ClipContext(from, from.add(dir.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			double far = Math.max(0, hit.getLocation().distanceTo(from) - 0.7);
			Vec3 feet = player.position();
			Vec3 to = feet;
			for (double d = far; d > 0.5; d -= 0.5) {
				Vec3 q = from.add(dir.scale(d)).add(0, -player.getEyeHeight() * 0.6, 0);
				AABB box = player.getBoundingBox().move(q.subtract(feet));
				if (level.noCollision(player, box)) {
					to = q;
					break;
				}
				box = box.move(0, 1, 0);
				if (level.noCollision(player, box)) {
					to = q.add(0, 1, 0);
					break;
				}
			}
			Vec3 a = feet.add(0, 1, 0);
			Vec3 b = to.add(0, 1, 0);
			Vec3 ab = b.subtract(a);
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(2), x -> x.isAlive() && !Fx.friendly(player, x))) {
				Vec3 c = e.getBoundingBox().getCenter();
				double t = ab.lengthSqr() < 1.0E-4 ? 0 : Math.max(0, Math.min(1, c.subtract(a).dot(ab) / ab.lengthSqr()));
				if (a.add(ab.scale(t)).distanceTo(c) < 1.5 + e.getBbWidth() * 0.5) {
					e.hurtServer(server, server.damageSources().playerAttack(player), 13.0F);
					Fx.burst(server, ModParticles.RIFT, c, 14, 0.25);
				}
			}
			Fx.line(server, ModParticles.RIFT, a, b, 0.25, 0.12);
			Fx.ring(server, ModParticles.RIFT, a, 0.3, 18, 0.25);
			player.teleportTo(to.x, to.y, to.z);
			player.setDeltaMovement(dir.scale(0.55));
			player.hurtMarked = true;
			player.resetFallDistance();
			server.playSound(null, to.x, to.y, to.z, ModSounds.RIFT_DASH, SoundSource.PLAYERS, 1.0F, 0.95F + level.random.nextFloat() * 0.15F);
			stack.hurtAndBreak(2, player, hand);
		}
		player.getCooldowns().addCooldown(stack, 32);
		return InteractionResult.SUCCESS;
	}
}
