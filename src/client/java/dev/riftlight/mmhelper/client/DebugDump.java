package dev.riftlight.mmhelper.client;

import dev.riftlight.mmhelper.client.data.StackRef;
import dev.riftlight.mmhelper.client.input.Keys;
import dev.riftlight.mmhelper.client.mixin.AbstractContainerScreenAccessor;
import dev.riftlight.mmhelper.client.util.Titles;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import static dev.riftlight.mmhelper.client.MiningMastersHelperClient.*;

public final class DebugDump {
	public static void init() {
		ScreenEvents.BEFORE_INIT.register((client, screen, w, h) -> {
			if (!(screen instanceof AbstractContainerScreen<?> acs)) return;
			ScreenKeyboardEvents.beforeKeyPress(screen).register((s, keyEvent) -> {
				if (!Keys.DEBUG.matches(keyEvent)) return;
				Slot hovered = ((AbstractContainerScreenAccessor) acs).mmhelper$getHoveredSlot();
				if (hovered != null && !hovered.getItem().isEmpty()) dumpSlot(hovered);
				else dumpLayout(acs);
			});
		});
	}

	private static void dumpSlot(Slot slot) {
		ItemStack s = slot.getItem();
		LOGGER.info("slot={} key={} item={} count={} name='{}' patch={}",
				slot.index, StackRef.keyOf(s), BuiltInRegistries.ITEM.getKey(s.getItem()),
				s.getCount(), s.getHoverName().getString(), s.getComponentsPatch());
	}

	private static void dumpLayout(AbstractContainerScreen<?> screen) {
		var slots = screen.getMenu().slots; // wtf is NonNullList can we be serious mojang
		int containerSlots = slots.size() - 36; // player inv size
		StringBuilder sb = new StringBuilder("layout title='" + Titles.clean(screen.getTitle()) + "'"); // rare stringbuilder usage in the wild
		for (int i = 0; i < containerSlots; i++) {
			if (i%9 == 0) sb.append("\n  row ").append(i / 9).append(": ");

			ItemStack stack = slots.get(i).getItem();
			String key = StackRef.keyOf(stack);
			String character = stack.isEmpty() ? "_" : key == null ? "." : key;
			sb.append(i).append(':').append(character).append(i%9 == 8 ? "" : " | ");
		}
		LOGGER.info(sb.toString());
	}
}