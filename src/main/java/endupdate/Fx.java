package endupdate;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Shared effects: particle shapes and area damage that knows who its friends are. */
public final class Fx {
	private Fx() {
	}

	public static void line(ServerLevel level, ParticleOptions p, Vec3 a, Vec3 b, double step, double spread) {
		Vec3 d = b.subtract(a);
		int n = Math.max(1, (int) (d.length() / step));
		for (int i = 0; i <= n; i++) {
			Vec3 q = a.add(d.scale(i / (double) n));
			level.sendParticles(p, true, false, q.x, q.y, q.z, 1, spread, spread, spread, 0.01);
		}
	}

	public static void ring(ServerLevel level, ParticleOptions p, Vec3 c, double radius, int count, double outward) {
		for (int i = 0; i < count; i++) {
			double a = i * Math.PI * 2 / count;
			level.sendParticles(p, true, false, c.x + Math.cos(a) * radius, c.y, c.z + Math.sin(a) * radius, 0, Math.cos(a), 0.05, Math.sin(a), outward);
		}
	}

	public static void burst(ServerLevel level, ParticleOptions p, Vec3 c, int count, double speed) {
		level.sendParticles(p, true, false, c.x, c.y, c.z, count, 0.2, 0.2, 0.2, speed);
	}

	/** True when the owner's attack should not touch this entity. */
	public static boolean friendly(Entity owner, Entity other) {
		if (other == owner || other.isSpectator()) {
			return true;
		}
		if (owner == null) {
			return false;
		}
		if (other instanceof TamableAnimal pet && owner instanceof LivingEntity living && pet.isOwnedBy(living)) {
			return true;
		}
		return owner.isPassengerOfSameVehicle(other) || owner.isAlliedTo(other) || (owner instanceof Player a && other instanceof Player b && !a.canHarmPlayer(b));
	}

	public static void area(ServerLevel level, Vec3 c, double radius, Predicate<LivingEntity> who, Consumer<LivingEntity> hit) {
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radius), who)) {
			if (e.isAlive() && e.getBoundingBox().getCenter().distanceTo(c) <= radius + e.getBbWidth() * 0.5) {
				hit.accept(e);
			}
		}
	}
}
