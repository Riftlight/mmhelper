package dev.riftlight.mmhelper.client.feature.recipes;

import dev.riftlight.mmhelper.client.data.IconStore;
import dev.riftlight.mmhelper.client.data.PinState;
import dev.riftlight.mmhelper.client.data.Recipe;
import dev.riftlight.mmhelper.client.data.StackRef;
import dev.riftlight.mmhelper.client.mixin.AbstractContainerScreenAccessor;
import dev.riftlight.mmhelper.client.screen.ScreenTracker;
import dev.riftlight.mmhelper.client.util.Titles;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PinnedRecipeRenderer {
	// consts
	private static final int PAD = 4;
	private static final int LINE = 10; // bc text is 9px tall + 1px space
	private static final int MARGIN = 1; // space to window edge

	// colors
	private static final int BACKGROUND = 0x66000000; // opacity is the same as scoreboard's (40%)
	private static final int TITLE = 0xFFbf965c;
	private static final int TEXT = 0xFFFFFFFF;
	private static final int DONE = 0xFF777777; // gray (or grey if youre #weird)

	// slot drawing
	// dark is top & left edges, light is bottom & right, mid is slot interior
	// colors sourced from https://codepen.io/101Computing/pen/vdPoMw/. probably in mcsrc somewhere but i was too lazy to find that
	private static final int SLOT = 18, ICON_PAD = 1, SLOT_DARK = 0xFF373737, SLOT_LIGHT = 0xFFFFFFFF, SLOT_MID = 0xFF8B8B8B;

	public static void drawHud(GuiGraphicsExtractor g, DeltaTracker dt) {
		if (ScreenTracker.isOpen()) return;
		Recipe recipe = PinState.get();
		if (recipe != null) drawList(g, recipe);
	}

	public static void drawInScreen(AbstractContainerScreen<?> screen, GuiGraphicsExtractor g) {
		Recipe recipe = PinState.get();
		if (recipe == null) return;
		if (Titles.clean(screen.getTitle()).equals("Crafting Menu")) drawGrid(g, recipe, screen);
		else drawList(g, recipe);
	}

	public static void drawList(GuiGraphicsExtractor g, Recipe r) {
		Font font = Minecraft.getInstance().font;
		List<StackRef> ings = r.totals();

		List<String> lines = new ArrayList<>();
		lines.add(r.output().name());
		for (StackRef ing : r.totals()) lines.add(ing.count() + "x " + ing.name());

		int w = 0;
		for (String s : lines) w = Math.max(w, font.width(s));
		int boxW = w + PAD*2, boxH = lines.size()*LINE + PAD*2;
		int x = Minecraft.getInstance().getWindow().getGuiScaledWidth() - boxW - MARGIN, y = MARGIN; // top right

		g.fill(x, y, x+boxW, y+boxH, BACKGROUND);
		g.text(font, lines.getFirst(), x+PAD, y+PAD, TITLE, false);
		for (int i = 0; i < ings.size(); i++) {
			StackRef ing = ings.get(i);
			String line = lines.get(i+1); // +1 accounts for title being [0]
			int ly = y + PAD + (i+1) * LINE;

			boolean has = InventoryCounts.has(ing.key()) >= ing.count();
			g.text(font, line, x+PAD, ly, has ? DONE : TEXT, false);
			// im actually too lazy to do component strikethrough so we are literally just going to draw a line through it
			if (has) g.fill(x+PAD, ly+4, x+PAD+font.width(line), ly+5, DONE);
		}
	}

	public static void drawGrid(GuiGraphicsExtractor g, Recipe r, AbstractContainerScreen<?> screen) {
		Font font = Minecraft.getInstance().font;
		AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor) screen;
		int guiLeft = acc.mmhelper$getLeftPos();
		int y = acc.mmhelper$getTopPos();
		int guiWidth = acc.mmhelper$getImageWidth();

		int boxW = SLOT*3 + PAD*2, boxH = LINE + SLOT*3 + PAD*2;
		int x = guiLeft + guiWidth + MARGIN; // right of the container
		if (x + boxW > screen.width) x = guiLeft - boxW - MARGIN; // no room so go left isntead

		g.fill(x, y, x+boxW, y+boxH, BACKGROUND);
		g.text(font, r.output().name(), x+PAD, y+PAD, TITLE, false);

		for (int i = 0; i < 9; i++) {
			int sx = x + PAD + (i % 3)*SLOT;
			int sy = y + PAD + LINE + (i/3) * SLOT;
			drawSlot(g, sx, sy);

			StackRef ref = r.grid().get(i);
			if (ref == null) continue;

			ItemStack icon = IconStore.icon(ref.key());
			if (icon.isEmpty()) {
				// this is a holdover from a recipe that was saved before icons existed. we'll just use a text backup, the user can reopen the recipe to overwrite the save. TODO: remove before release probably no point
				g.text(font, ref.key().substring(0,1), sx +6, sy +6, TEXT, false);
				continue;
			}
			ItemStack shown = icon.copyWithCount(ref.count());
			g.item(shown, sx +ICON_PAD, sy +ICON_PAD);
			g.itemDecorations(font, shown, sx +ICON_PAD, sy +ICON_PAD);
		}
	}

	private static void drawSlot(GuiGraphicsExtractor g, int x, int y) {
		g.fill(x, y, x+SLOT, y+SLOT, SLOT_LIGHT); // base white becomes bottom and right edges
		g.fill(x, y, x+SLOT-1, y+1, SLOT_DARK); // top edge
		g.fill(x, y, x+1, y+SLOT-1, SLOT_DARK); // left edge
		g.fill(x+1, y+1, x+SLOT-1, y+SLOT-1, SLOT_MID); // inside
		g.fill(x+SLOT-1, y, x+SLOT, y+1, SLOT_MID); // top right corner
		g.fill(x, y+SLOT-1, x+1, y+SLOT, SLOT_MID); // bottom left corner
	}

	private static String fit(Font font, String s, int maxWidth) {
		while (s.length() > 1 && font.width(s) > maxWidth) s = s.substring(0, s.length()-1);
		return s;
	}
}
