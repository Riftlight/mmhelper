package dev.riftlight.mmhelper.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class MiningMastersHelperClient implements ClientModInitializer {
	public static final Identifier HUD_ID = Identifier.fromNamespaceAndPath("mmhelper", "recipe_overlay");

	@Override
	public void onInitializeClient() {
//		HUDElementRegistry.attachElementBefore(VanillaHudElements.CHAT, )
	}
}