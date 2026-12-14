package dev.riftlight.mmhelper.client.data;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

public record StackRef(String key, String name, int count) {
	public static StackRef of(ItemStack stack) {
		String key = keyOf(stack);
		return key == null ? null : new StackRef(key, stack.getHoverName().getString(), stack.getCount());
	}

	public static String keyOf(ItemStack stack) {
		if (stack.isEmpty()) return null;
		CustomModelData customModelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		if (customModelData != null && !customModelData.strings().isEmpty()) return customModelData.strings().getFirst();
		String name = stack.getHoverName().getString().strip();
		if (name.isEmpty()) return null; // panes
		return BuiltInRegistries.ITEM.getKey(stack.getItem()) + "|" + name;
	}
}
