package dev.riftlight.mmhelper.client.feature.recipes;

import dev.riftlight.mmhelper.client.data.PinState;
import dev.riftlight.mmhelper.client.data.StackRef;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class InventoryCounts {
	private static final Map<String, Integer> counts = new HashMap<>();

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(InventoryCounts::refresh);
	}

	private static void refresh(Minecraft client) {
		counts.clear();
		if (client.player == null || PinState.get() == null) return;
		Inventory inv = client.player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack stack = inv.getItem(i);
			String key = StackRef.keyOf(stack);
			if (key != null) counts.merge(key, stack.getCount(), Integer::sum);
		}
	}

	public static int has(String key) {return counts.getOrDefault(key, 0); }
}
