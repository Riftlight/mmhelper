package dev.riftlight.mmhelper.client.data;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import static dev.riftlight.mmhelper.client.MiningMastersHelperClient.*;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class IconStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type MAP_TYPE = new TypeToken<LinkedHashMap<String, JsonElement>>(){}.getType();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID).resolve("items.json");

	private static Map<String, JsonElement> json = new LinkedHashMap<>();
	private static final Map<String, ItemStack> decoded = new HashMap<>();
	public static void load() {
		if (!Files.exists(FILE)) return;
		try (Reader r = Files.newBufferedReader(FILE)) {
			Map<String, JsonElement> loaded = GSON.fromJson(r, MAP_TYPE);
			if (loaded != null) json = loaded;
		} catch (Exception e) {
			LOGGER.error("Could not read {}", FILE, e);
		}
	}

	public static void put(String key, ItemStack stack) {
		if (json.containsKey(key)) return;
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;

		ItemStack copy = stack.copy();
		copy.remove(DataComponents.LORE);
		JsonElement encoded = ItemStackTemplate.CODEC.encodeStart(ops(level), ItemStackTemplate.fromNonEmptyStack(copy))
				.resultOrPartial(err -> LOGGER.warn("could not encode icon {}: {}", key, err)).orElse(null);
		if (encoded == null) return;

		json.put(key, encoded);
		save();
	}
	private static DynamicOps<JsonElement> ops(ClientLevel level) {
		return RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
	}

	public static ItemStack icon(String key) {
		ItemStack cached = decoded.get(key);
		if (cached != null) return cached;

		JsonElement e = json.get(key);
		ClientLevel level = Minecraft.getInstance().level;
		if (e == null || level == null) return ItemStack.EMPTY;

		ItemStack stack = ItemStackTemplate.CODEC.parse(ops(level), e)
				.resultOrPartial(err -> LOGGER.warn("could not decode icon {}: {}", key, err))
				.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
		if (stack.isEmpty()) return ItemStack.EMPTY; // is there a more elegant way of doing this?

		ItemStack one = stack.copyWithCount(1);
		decoded.put(key, one); // cache
		return one;
	}

	private static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Path temp = FILE.resolveSibling("items.json.tmp");
			Files.writeString(temp, GSON.toJson(json, MAP_TYPE));
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			LOGGER.error("Cloud not save {}", FILE, e);
		}
	}
}
