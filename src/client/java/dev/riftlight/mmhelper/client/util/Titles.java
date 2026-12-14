package dev.riftlight.mmhelper.client.util;

import net.minecraft.network.chat.Component;

import java.util.regex.Pattern;

public class Titles {
	public static String clean(Component title) {
		return title.getString().replaceAll("\u200C", "").replaceAll("\\s+", " ").strip(); // fsr when printed they had some zwnjs in them hence this class
	}

	public static boolean isViewing(String cleaned) {
		return Pattern.compile("^Viewing (.+) Recipe$").matcher(cleaned).matches();
	}
}
