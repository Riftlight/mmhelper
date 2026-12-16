package dev.riftlight.mmhelper.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import dev.riftlight.mmhelper.client.MiningMastersHelperClient;

public class Keys {
	public static final KeyMapping.Category CAT = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MiningMastersHelperClient.MOD_ID, "main"));
	public static final KeyMapping PIN_RECIPE = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.mmhelper.pin_recipe", InputConstants.Type.KEYBOARD, InputConstants.KEY_P, CAT)
	);
	public static final KeyMapping DEBUG = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.mmhelper.debug", InputConstants.Type.KEYBOARD, InputConstants.KEY_F8, CAT)
	);

	public static void noop() {} // scuffed af but static vars init kept happening after mc initialized GameOptions which crashed on startup so we force it to load statics by just calling a method
}
