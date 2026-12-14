package dev.riftlight.mmhelper.client.feature.recipes;

import dev.riftlight.mmhelper.client.data.PinState;
import dev.riftlight.mmhelper.client.data.Recipe;
import dev.riftlight.mmhelper.client.data.RecipeStore;
import dev.riftlight.mmhelper.client.data.StackRef;
import dev.riftlight.mmhelper.client.input.Keys;
import dev.riftlight.mmhelper.client.mixin.AbstractContainerScreenAccessor;
import dev.riftlight.mmhelper.client.screen.ScreenTracker;
import dev.riftlight.mmhelper.client.util.Titles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

import static dev.riftlight.mmhelper.client.MiningMastersHelperClient.*;

public final class RecipePin {
	public static void init() {
		RecipeStore.load();
		InventoryCounts.init();

		ScreenEvents.BEFORE_INIT.register((client, screen, w, h) -> {
			if (!(screen instanceof AbstractContainerScreen<?> acs)) return;

			ScreenKeyboardEvents.beforeKeyPress(screen).register((s, keyEvent) -> {
				if (Keys.PIN_RECIPE.matches(keyEvent)) onPinKey(acs);
			});
			ScreenEvents.afterTick(screen).register(s -> autoCapture(acs));
			ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, delta) ->
					PinnedRecipeRenderer.drawInScreen(acs, graphics));
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (Keys.PIN_RECIPE.consumeClick())
				if (client.player != null && !ScreenTracker.isOpen()) PinState.clear();
		});

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "pinned_recipe"), PinnedRecipeRenderer::drawHud);
	}

	private static void autoCapture(AbstractContainerScreen<?> screen) {
		if (!Titles.isViewing(Titles.clean(screen.getTitle()))) return;
		Recipe rec = RecipeCapture.read(screen);
		if (rec != null) RecipeStore.put(rec);
	}

	private static void onPinKey(AbstractContainerScreen<?> screen) {
		String title = Titles.clean(screen.getTitle());
		if (Titles.isViewing(title)) {
			Recipe rec = RecipeCapture.read(screen);
			if (rec != null) { RecipeStore.put(rec); PinState.toggle(rec.output().key()); }
			return;
		}
		if (title.equals("Recipes")) {
			Slot hovered = ((AbstractContainerScreenAccessor) screen).mmhelper$getHoveredSlot();
			if (hovered == null) return;
			String key = StackRef.keyOf(hovered.getItem());
			if (key != null && RecipeStore.find(key) != null) PinState.toggle(key);
			return; // pane or not seen yet probably
		}
		PinState.clear(); // any other screen so we just toggle it off basically
	}
}
