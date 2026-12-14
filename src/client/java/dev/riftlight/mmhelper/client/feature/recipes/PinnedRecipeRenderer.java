package dev.riftlight.mmhelper.client.feature.recipes;

import dev.riftlight.mmhelper.client.data.PinState;
import dev.riftlight.mmhelper.client.data.Recipe;
import dev.riftlight.mmhelper.client.data.StackRef;
import dev.riftlight.mmhelper.client.screen.ScreenTracker;
import dev.riftlight.mmhelper.client.util.Titles;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.ArrayList;
import java.util.List;

public class PinnedRecipeRenderer {
	// consts
	private static final int PAD = 4;
	private static final int LINE = 10; // bc text is 9px tall + 1px space
	private static final int MARGIN = 6; // space to window edge

	// colors
	private static final int BACKGROUND = 0x80000000; // just half opacity black (argb)
	private static final int TITLE = 0xFFbf965c;
	private static final int TEXT = 0xFFFFFFFF;

	public static void drawHud(GuiGraphicsExtractor g, DeltaTracker dt) {
		if (ScreenTracker.isOpen()) return;
		Recipe recipe = PinState.get();
		if (recipe != null) drawList(g, recipe);
	}

	public static void drawInScreen(AbstractContainerScreen<?> screen, GuiGraphicsExtractor g) {
		Recipe recipe = PinState.get();
		if (recipe == null) return;
		if (Titles.clean(screen.getTitle()).equals("Crafting Menu")) drawGrid(g, recipe);
		else drawList(g, recipe);
	}

	public static void drawList(GuiGraphicsExtractor g, Recipe r) {
		Font font = Minecraft.getInstance().font;

		List<String> lines = new ArrayList<>();
		lines.add(r.output().name());
		for (StackRef ing : r.totals()) lines.add(ing.count() + "x " + ing.name());

		int w = 0;
		for (String s : lines) w = Math.max(w, font.width(s));
		int boxW = w + PAD*2, boxH = lines.size()*LINE + PAD*2;
		int x = Minecraft.getInstance().getWindow().getGuiScaledWidth() - boxW - MARGIN, y = MARGIN; // top right

		g.fill(x, y, x+boxW, y+boxH, BACKGROUND);
		for (int i = 0; i < lines.size(); i++) {
			g.text(font, lines.get(i), x+PAD, y+PAD + i*LINE, i == 0 ? TITLE : TEXT, false);
		}
	}

	public static void drawGrid(GuiGraphicsExtractor g, Recipe r) {

	}
}
