package endupdate.item;

import endupdate.ModSounds;
import endupdate.entity.Moonring;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right-click: throw it. It knows the way back. */
public class MoonringItem extends LoreItem {
	public MoonringItem(Properties props) {
		super(props);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			Moonring.launch(server, player, 12.0F);
			server.playSound(null, player.blockPosition(), ModSounds.RING_THROW, SoundSource.PLAYERS, 1.0F, 1.0F);
			stack.hurtAndBreak(1, player, hand);
		}
		player.getCooldowns().addCooldown(stack, 24);
		return InteractionResult.SUCCESS;
	}
}
