package dev.riftlight.mmhelper.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("hoveredSlot") Slot mmhelper$getHoveredSlot();
	@Accessor("leftPos") int mmhelper$getLeftPos();
	@Accessor("topPos") int mmhelper$getTopPos();
	@Accessor("imageWidth") int mmhelper$getImageWidth();
}
