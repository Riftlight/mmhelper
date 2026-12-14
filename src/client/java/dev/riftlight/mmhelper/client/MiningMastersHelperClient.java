package dev.riftlight.mmhelper.client;

import dev.riftlight.mmhelper.HUDOverlay;
import dev.riftlight.mmhelper.client.feature.recipes.RecipePin;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MiningMastersHelperClient implements ClientModInitializer {
	public static final String MOD_ID = "mmhelper";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("mmhelper", "recipe_overlay");

	@Override
	public void onInitializeClient() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, HUD_ID, HUDOverlay::renderList);
		RecipePin.init();
		DebugDump.init();
	}
}