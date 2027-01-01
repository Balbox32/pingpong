package endupdate.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** An item with a line of description under its name, taken from the language file. */
public class LoreItem extends Item {
	public LoreItem(Properties props) {
		super(props);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable(this.getDescriptionId() + ".lore").withStyle(ChatFormatting.DARK_AQUA));
		super.appendHoverText(stack, ctx, display, out, flag);
	}
}
