package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorGeneratorType;
import com.kurokku.structor.StructorState;
import com.kurokku.structor.screen.StructorCustomizeScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.MoreOptionsDialog;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.LiteralText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MoreOptionsDialog.class)
public class MoreOptionsDialogMixin {

    private ButtonWidget structorTypeButton;
    private ButtonWidget structorCustomizeButton;
    private boolean isDialogVisible = false;

    @Shadow
    private java.util.Optional field_25049;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        if (structorCustomizeButton == null) return;

        boolean isStructor = field_25049.isPresent() &&
                field_25049.get() instanceof StructorGeneratorType;

        StructorState.structorWorldTypeSelected = isStructor;
        structorCustomizeButton.visible = isStructor && isDialogVisible;
    }

    @Inject(method = "method_28092", at = @At("TAIL"))
    private void onInit(CreateWorldScreen parent, MinecraftClient client, TextRenderer textRenderer, CallbackInfo ci) {
        int j = parent.width / 2 + 5;
        CreateWorldScreenAccessor accessor = (CreateWorldScreenAccessor) parent;

        structorCustomizeButton = accessor.invokeAddButton(new ButtonWidget(
                j, 120, 150, 20,
                new LiteralText("Customize"),
                button -> client.openScreen(new StructorCustomizeScreen(parent))
        ));
        structorCustomizeButton.visible = false;
    }

    @Inject(method = "setVisible", at = @At("TAIL"))
    private void onSetVisible(boolean visible, CallbackInfo ci) {
        isDialogVisible = visible;
        if (structorCustomizeButton != null) {
            structorCustomizeButton.visible = visible && StructorState.structorWorldTypeSelected;
        }
    }
}