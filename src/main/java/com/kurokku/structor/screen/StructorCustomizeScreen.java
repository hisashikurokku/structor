package com.kurokku.structor.screen;

import com.kurokku.structor.StructorState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.TranslatableText;

public class StructorCustomizeScreen extends Screen {

    private final Screen parent;
    private boolean showError = false;

    private ButtonWidget villageButton;
    private ButtonWidget shipwreckButton;

    public StructorCustomizeScreen(Screen parent) {
        super(new LiteralText("Structor Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.width / 2;

        // village button
        villageButton = new ButtonWidget(
                centerX - 100, centerY - 220,
                200, 20,
                buildLabel("Village", StructorState.spawnVillageEnabled),
                button -> {
                    StructorState.spawnVillageEnabled = !StructorState.spawnVillageEnabled;
                    button.setMessage(buildLabel("Village", StructorState.spawnVillageEnabled));
                    showError = false;
                }
        );
        this.addButton(villageButton);

        // shipwreck button
        shipwreckButton = new ButtonWidget(
                centerX - 100, centerY - 195,
                200, 20,
                buildLabel("Shipwreck", StructorState.spawnShipwreckEnabled),
                button -> {
                    StructorState.spawnShipwreckEnabled = !StructorState.spawnShipwreckEnabled;
                    button.setMessage(buildLabel("Shipwreck", StructorState.spawnShipwreckEnabled));
                    showError = false;
                }
        );
        this.addButton(shipwreckButton);

        // done button
        this.addButton(new ButtonWidget(
                centerX - 100, centerY - 145,
                200, 20,
                new TranslatableText("gui.done"),
                button -> {
                    if (!StructorState.spawnVillageEnabled && !StructorState.spawnShipwreckEnabled) {
                        showError = true;
                        return;
                    }
                    showError = false;
                    this.client.openScreen(parent);
                }
        ));

        // back button
        this.addButton(new ButtonWidget(
           centerX - 100, centerY + 40,
           200, 20,
           new TranslatableText("gui.back"),
           button -> this.client.openScreen(parent)
        ));
    }

    private LiteralText buildLabel(String name, boolean enabled) {
        return new LiteralText(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);

        drawCenteredText(matrices, this.textRenderer,
                StringRenderable.plain("Structor Settings"),
                this.width / 2, this.height / 2 - 150, 0xFFFFFF);

        drawCenteredText(matrices, this.textRenderer,
                StringRenderable.plain("Spawn Type (select one or more)"),
                this.width / 2, this.height / 2 - 132, 0xAAAAAA);

        if (showError) {
            drawCenteredText(matrices, this.textRenderer,
                    StringRenderable.plain("You need to select at least one seed type!"),
                    this.width / 2, this.height / 2 + 50, 0xFF4444);
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
