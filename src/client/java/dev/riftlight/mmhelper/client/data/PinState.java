package dev.riftlight.mmhelper.client.data;

public final class PinState {
	private static String pinnedKey;

	public static Recipe get() {return pinnedKey == null ? null : RecipeStore.find(pinnedKey);}

	public static void toggle(String outputKey) {
		pinnedKey = outputKey.equals(pinnedKey) ? null : outputKey;
	}
	public static void clear() { pinnedKey = null; }
}