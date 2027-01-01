package endupdate;

import endupdate.world.ModWorld;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** The End Update: the outer islands wake up. */
public class EndUpdate implements ModInitializer {
	public static final String ID = "endupdate";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	@Override
	public void onInitialize() {
		ModParticles.init();
		ModSounds.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModWorld.init();
		VoidGrace.init();
	}
}
