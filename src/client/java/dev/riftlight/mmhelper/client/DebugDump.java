package dev.riftlight.mmhelper.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.riftlight.mmhelper.client.input.Keys;
import dev.riftlight.mmhelper.client.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import static dev.riftlight.mmhelper.client.MiningMastersHelperClient.LOGGER;

public final class DebugDump {
	private static Screen hooked; // last screen  attached a handler to

	public static void init() {
		KeyMapping key = Keys.DEBUG;
		ScreenEvents.BEFORE_INIT.register((client, screen, w, h) -> {
			LOGGER.info("{} {}", screen instanceof AbstractContainerScreen<?> acs, screen == hooked);
			if (!(screen instanceof AbstractContainerScreen<?> acs) || screen == hooked) return;
			hooked = screen;
			ScreenKeyboardEvents.beforeKeyPress(screen).register((s, keyEvent) -> {
				if (!key.matches(keyEvent)) return;
				Slot hovered = ((AbstractContainerScreenAccessor) acs).mmhelper$getHoveredSlot();
				if (hovered != null)  {
					dump(hovered);
				} else LOGGER.info("hovered is null");
			});
		});
	}

	private static void dump(Slot slot) {
		ItemStack s = slot.getItem();
		if (s.isEmpty()) return;
		LOGGER.info("slot={} item={} count={} name='{}' patch={}",
				slot.index,
				BuiltInRegistries.ITEM.getKey(s.getItem()),
				s.getCount(),
				s.getHoverName().getString(),
				s.getComponentsPatch());
	}
}