package dev.riftlight.mmhelper.client;

import dev.riftlight.mmhelper.client.feature.recipes.RecipePin;
import dev.riftlight.mmhelper.client.input.Keys;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MiningMastersHelperClient implements ClientModInitializer {
	public static final String MOD_ID = "mmhelper";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		Keys.noop();
		RecipePin.init();
		DebugDump.init();
	}
}