package dev.riftlight.mmhelper.client.screen;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;

public class ScreenTracker {
	private static Screen current;

	public static void init() {
		ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> current = screen);
		ScreenEvents.BEFORE_INIT.register((client, screen, w, h) ->
				ScreenEvents.remove(screen).register(s ->  {if (current == s) current = null; })
		);
	}

	public static boolean isOpen() {return current != null;}
}
