package endupdate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Full stellarite armor: the void hands you back to the last ground you stood on. */
public final class VoidGrace {
	private record Safe(ResourceKey<Level> dim, Vec3 pos) {
	}

	private static final Map<UUID, Safe> SAFE = new HashMap<>();
	private static final Map<UUID, Long> READY = new HashMap<>();
	private static final int COOLDOWN = 20 * 20;

	private VoidGrace() {
	}

	public static boolean wearing(ServerPlayer p) {
		return p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.STELLARITE_HELMET) && p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.STELLARITE_CHESTPLATE)
				&& p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.STELLARITE_LEGGINGS) && p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.STELLARITE_BOOTS);
	}

	static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				tick(p);
			}
		});
	}

	private static void tick(ServerPlayer p) {
		ServerLevel level = p.level();
		if (p.onGround() && p.tickCount % 5 == 0 && !level.getBlockState(p.getOnPos()).isAir()) {
			SAFE.put(p.getUUID(), new Safe(level.dimension(), p.position()));
		}
		if (p.getY() > level.getMinY() - 12 || p.isSpectator() || p.getAbilities().flying || !wearing(p)) {
			return;
		}
		Safe safe = SAFE.get(p.getUUID());
		long now = level.getGameTime();
		if (safe == null || safe.dim() != level.dimension() || now < READY.getOrDefault(p.getUUID(), 0L)) {
			return;
		}
		READY.put(p.getUUID(), now + COOLDOWN);
		p.stopRiding();
		p.teleportTo(safe.pos().x, safe.pos().y + 1.5, safe.pos().z);
		p.setDeltaMovement(Vec3.ZERO);
		p.hurtMarked = true;
		p.resetFallDistance();
		p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false, true));
		p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1, false, false, true));
		level.playSound(null, p.blockPosition(), ModSounds.VOID_GRACE, SoundSource.PLAYERS, 1.5F, 1.0F);
		Fx.ring(level, ModParticles.STAR_SPARK, safe.pos().add(0, 0.3, 0), 0.5, 40, 0.35);
		p.displayClientMessage(Component.translatable("message.endupdate.void_grace"), true);
	}
}
