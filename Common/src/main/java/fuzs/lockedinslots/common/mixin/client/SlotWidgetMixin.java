package fuzs.lockedinslots.common.mixin.client;

import fuzs.lockedinslots.common.client.handler.NoSlotInteractionHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
abstract class SlotWidgetMixin extends AbstractWidget {

    public SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "extractWidgetRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 0))
    private void extractWidgetRenderState$renderLockedSlot(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        SlotWidget slotWidget = SlotWidget.class.cast(this);
        Slot slot = slotWidget.slot();
        // Render our item icon for slots that have an item in them,
        // vanilla only renders for empty slots which we handle in the other method.
        if (slot.hasItem() && slot.isActive()) {
            NoSlotInteractionHandler.getNoItemIcon(slot)
                    .ifPresent((Identifier identifier) -> graphics.blitSprite(GuiPipeline.TEXTURED,
                            identifier,
                            slotWidget.getX() + 1,
                            slotWidget.getY() + 1,
                            16,
                            16));
        }
    }

    @ModifyVariable(method = "extractWidgetRenderState", at = @At("STORE"))
    private Identifier extractWidgetRenderState$replaceNoItemIcon(Identifier icon, GuiGraphicsExtractor graphics) {
        // replace the vanilla item icon in case one is present
        return NoSlotInteractionHandler.getNoItemIcon(SlotWidget.class.cast(this).slot()).orElse(icon);
    }
}
