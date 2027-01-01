package endupdate;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent RIFT_DASH = reg("rift_dash");
	public static final SoundEvent STAR_CALL = reg("star_call");
	public static final SoundEvent STAR_IMPACT = reg("star_impact");
	public static final SoundEvent RING_THROW = reg("ring_throw");
	public static final SoundEvent PRISM_SHOT = reg("prism_shot");
	public static final SoundEvent SINGULARITY = reg("singularity");
	public static final SoundEvent NOVA = reg("nova");
	public static final SoundEvent UPDRAFT = reg("updraft");
	public static final SoundEvent VOID_GRACE = reg("void_grace");
	public static final SoundEvent SKYRAY_SONG = reg("skyray_song");
	public static final SoundEvent JELLY = reg("jelly");
	public static final SoundEvent LUMOTH = reg("lumoth");
	public static final SoundEvent HART = reg("hart");
	public static final SoundEvent SHARD = reg("shard");
	public static final SoundEvent STALKER = reg("stalker");
	public static final SoundEvent SENTINEL = reg("sentinel");
	public static final SoundEvent SOFT_HURT = reg("soft_hurt");
	public static final SoundEvent ASTRONOMER_VOICE = reg("astronomer_voice");
	public static final SoundEvent ASTRONOMER_HURT = reg("astronomer_hurt");
	public static final SoundEvent ASTRONOMER_DEATH = reg("astronomer_death");
	public static final SoundEvent BOSS_THEME = reg("boss_theme");

	static {
		for (String music : new String[] {"music.grove", "music.steppe", "music.prism", "music.inkfen", "music.reef"}) {
			reg(music);
		}
	}

	private static SoundEvent reg(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, EndUpdate.id(name), SoundEvent.createVariableRangeEvent(EndUpdate.id(name)));
	}

	static void init() {
	}
}
