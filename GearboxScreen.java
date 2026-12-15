package com.vaz2107.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.vaz2107.client.Vaz2107ClientMod;
import com.vaz2107.entity.Vaz2107Entity;
import com.vaz2107.network.CarShiftPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class GearboxScreen extends Screen {
    private final Vaz2107Entity car;

    // 7 H-Pattern gate buttons: 1, 3, 5 (top row), N (center), 2, 4, R (bottom row)
    private record GateSlot(int gear, String label, int offsetX, int offsetY, int w, int h) {}

    private static final GateSlot[] GATES = new GateSlot[]{
            new GateSlot(1, "1", -68, -56, 36, 32),
            new GateSlot(3, "3", -18, -56, 36, 32),
            new GateSlot(5, "5",  32, -56, 36, 32),
            new GateSlot(0, "N", -72, -14, 144, 28),
            new GateSlot(2, "2", -68,  24, 36, 32),
            new GateSlot(4, "4", -18,  24, 36, 32),
            new GateSlot(-1, "R", 32,  24, 36, 32)
    };

    public GearboxScreen(Vaz2107Entity car) {
        super(Component.translatable("screen.vaz2107.gearbox"));
        this.car = car;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Intentionally empty: disables Minecraft 1.21.1 background darkening & blur
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {
        // Intentionally empty: completely disables Minecraft 1.21.1 screen blur shader
    }

    @Override
    public void tick() {
        super.tick();
        if (this.car == null || this.car.isRemoved() || this.minecraft == null || this.minecraft.player == null
                || this.minecraft.player.getVehicle() != this.car) {
            this.onClose();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Leather shift-boot housing frame
        int boxW = 196;
        int boxH = 176;
        int left = cx - boxW / 2;
        int top = cy - boxH / 2;

        g.fill(left - 2, top - 2, left + boxW + 2, top + boxH + 2, 0xFF9CA3AF);
        g.fill(left, top, left + boxW, top + boxH, 0xCC14171D);

        // Header title
        g.drawCenteredString(this.font, Component.translatable("screen.vaz2107.gearbox_title"), cx, top + 8, 0xFFF3F4F6);

        // Live Clutch Pedal [C] indicator
        boolean clutchDown = isClutchHeld();
        Component clutchText = Component.translatable(
                clutchDown ? "screen.vaz2107.clutch_ready" : "screen.vaz2107.clutch_hold"
        );
        int clutchColor = clutchDown ? 0xFF4ADE80 : 0xFFF87171;
        g.drawCenteredString(this.font, clutchText, cx, top + 20, clutchColor);

        // Metallic H-pattern tracks behind gates
        g.fill(cx - 52, cy - 30, cx - 48, cy + 30, 0xFF4B5563); // 1 - 2 track
        g.fill(cx - 2,  cy - 30, cx + 2,  cy + 30, 0xFF4B5563); // 3 - 4 track
        g.fill(cx + 48, cy - 30, cx + 52, cy + 30, 0xFF4B5563); // 5 - R track

        int activeGear = this.car.getCurrentGear();

        for (GateSlot gate : GATES) {
            int gx1 = cx + gate.offsetX;
            int gy1 = cy + gate.offsetY;
            int gx2 = gx1 + gate.w;
            int gy2 = gy1 + gate.h;

            boolean hovered = mouseX >= gx1 && mouseX <= gx2 && mouseY >= gy1 && mouseY <= gy2;
            boolean selected = (activeGear == gate.gear);

            int borderColor;
            int bgColor;
            if (selected) {
                borderColor = 0xFF22C55E;
                bgColor = 0xCC14532D;
            } else if (hovered) {
                borderColor = clutchDown ? 0xFFFACC15 : 0xFFEF4444;
                bgColor = clutchDown ? 0xCC422006 : 0xCC450A0A;
            } else {
                borderColor = 0xFF6B7280;
                bgColor = 0xCC1F2937;
            }

            g.fill(gx1 - 1, gy1 - 1, gx2 + 1, gy2 + 1, borderColor);
            g.fill(gx1, gy1, gx2, gy2, bgColor);

            int textColor = gate.gear == -1 ? 0xFFF87171 : (selected ? 0xFF86EFAC : 0xFFFFFFFF);
            g.drawCenteredString(this.font, gate.label, (gx1 + gx2) / 2, (gy1 + gy2) / 2 - 4, textColor);
        }

        g.drawCenteredString(this.font,
                Component.translatable("screen.vaz2107.gearbox_hint"),
                cx, top + boxH - 14, 0xFF9CA3AF);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int cx = this.width / 2;
            int cy = this.height / 2;

            for (GateSlot gate : GATES) {
                int gx1 = cx + gate.offsetX;
                int gy1 = cy + gate.offsetY;
                int gx2 = gx1 + gate.w;
                int gy2 = gy1 + gate.h;

                if (mouseX >= gx1 && mouseX <= gx2 && mouseY >= gy1 && mouseY <= gy2) {
                    PacketDistributor.sendToServer(new CarShiftPayload((byte) gate.gear));
                    if (isClutchHeld()) {
                        this.onClose();
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == Vaz2107ClientMod.KEY_GEARBOX.getKey().getValue() || keyCode == InputConstants.KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        if (keyCode == Vaz2107ClientMod.KEY_CLUTCH.getKey().getValue()) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean isClutchHeld() {
        long win = Minecraft.getInstance().getWindow().getWindow();
        int code = Vaz2107ClientMod.KEY_CLUTCH.getKey().getValue();
        return code != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(win, code);
    }
}
