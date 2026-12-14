package dev.riftlight.mmhelper.client.feature.recipes;

import dev.riftlight.mmhelper.client.data.Recipe;
import dev.riftlight.mmhelper.client.data.StackRef;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.ArrayList;
import java.util.List;

public final class RecipeCapture {
	private static int index(int x, int y) {return y*9+x;}

	static final int OUTPUT = index(6, 2);
	static final int[] GRID = {
			index(2,1), index(3,1), index(4,1),
			index(2,2), index(3,2), index(4,2),
			index(2,3), index(3,3), index(4,3)	
	}; // what an extraordinarily terrible way to do this!

	public static Recipe read(AbstractContainerScreen<?> screen) {
		var menu = screen.getMenu();
		if (menu.slots.size() < 45) return null;
		StackRef out = StackRef.of(menu.getSlot(OUTPUT).getItem());
		if (out == null) return null;
		List<StackRef> grid = new ArrayList<>(9);
		for (int i : GRID) grid.add(StackRef.of(menu.getSlot(i).getItem()));
		return new Recipe(Recipe.SCHEMA, out, grid);
	}
}
