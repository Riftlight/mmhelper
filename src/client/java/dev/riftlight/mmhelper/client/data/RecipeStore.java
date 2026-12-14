package dev.riftlight.mmhelper.client.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

import static dev.riftlight.mmhelper.client.MiningMastersHelperClient.*;


public class RecipeStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type MAP_TYPE = new TypeToken<LinkedHashMap<String, Recipe>>(){}.getType();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID).resolve("recipes.json");

	private static Map<String, Recipe> recipes = new LinkedHashMap<>();

	public static void load() {
		if (!Files.exists(FILE)) return;
		try (Reader r = Files.newBufferedReader(FILE)) {
			Map<String, Recipe> loaded = GSON.fromJson(r, MAP_TYPE);
			if (loaded != null) recipes = loaded;
		} catch (Exception e) {
			LOGGER.error("Could not read {}; starting with no known recipes", FILE, e);
		}
	}

	public static Recipe find(String outputKey) { return recipes.get(outputKey); }

	public static void put(Recipe recipe) {
		Recipe old = recipes.put(recipe.output().key(), recipe);
		if (!recipe.equals(old)) {
			LOGGER.info("Saved recipe for '{}'", recipe.output().name());
			save();
		}
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Path temp = FILE.resolveSibling("recipes.json.tmp"); // we're writing and then renaming so crashing wont ever corrupt the file and make it unreadable, which would be annoying and require manual redo of the whole file
			Files.writeString(temp, GSON.toJson(recipes, MAP_TYPE));
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

		} catch (IOException e) {
			LOGGER.error("Cloud not save {}", FILE, e);
		}
	}
}
