package com.vaz2107.client.gui;

import com.mojang.math.Axis;
import com.vaz2107.entity.Vaz2107Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Locale;

public class WindshieldAndDashboardOverlay {
    // 44 deterministic raindrop positions across the windshield (normalized 0.0..1.0)
    private static final float[][] DROPS = new float[44][3];

    static {
        long seed = 21072026L;
        for (int i = 0; i < DROPS.length; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float nx = ((seed >>> 33) & 0xFFFF) / 65535.0f;
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float ny = ((seed >>> 33) & 0xFFFF) / 65535.0f;
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            float size = 4.0f + (((seed >>> 33) & 0xFFFF) / 65535.0f) * 7.0f;
            DROPS[i][0] = 0.04f + nx * 0.92f;
            DROPS[i][1] = 0.04f + ny * 0.84f;
            DROPS[i][2] = size;
        }
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !(player.getVehicle() instanceof Vaz2107Entity car)) {
            return;
        }

        int w = g.guiWidth();
        int h = g.guiHeight();

        // 1. First-person Windshield Raindrops & Sweeping Wiper Blades
        if (mc.options.getCameraType().isFirstPerson()) {
            renderWindshieldRainAndWipers(g, car, w, h);
        }

        // 2. Compact Lada VAZ-2107 Dashboard HUD (bottom-right above hotbar)
        renderDashboardHud(g, mc, car, w, h);
    }

    private static void renderWindshieldRainAndWipers(GuiGraphics g, Vaz2107Entity car, int w, int h) {
        float wetness = car.getGlassWetness();
        float wiperAngle = car.getWiperAngle(); // 0 = parked horizontal right, 1 = swept left/up

        if (wetness > 0.01f) {
            // Subtle cool rain film tint across the glass when heavily wet
            int filmAlpha = (int) (wetness * 38.0f);
            g.fill(0, 0, w, h, (filmAlpha << 24) | 0x008BB8D8);

            int visibleDrops = Math.min(DROPS.length, (int) Math.ceil(wetness * DROPS.length));
            float tickDrift = (car.tickCount % 200) * 0.0006f * wetness;

            for (int i = 0; i < visibleDrops; i++) {
                float nx = DROPS[i][0];
                float ny = (DROPS[i][1] + tickDrift * (0.6f + (i % 3) * 0.3f)) % 0.90f;
                int r = Math.max(2, Math.round(DROPS[i][2] * (0.65f + 0.55f * wetness)));

                int dx = Math.round(nx * w);
                int dy = Math.round(ny * h);

                // Skip droplets currently inside the active wiper sweep arc
                if (wiperAngle > 0.05f && ny > 0.32f && nx > 0.14f && nx < 0.86f) {
                    float sweepCutoff = 0.86f - wiperAngle * 0.72f;
                    if (nx >= sweepCutoff) {
                        continue;
                    }
                }

                // Translucent water droplet body + vertical trickle streak + bright rim highlight
                int dropAlpha = (int) Mth.clamp(85 + wetness * 115, 70, 200);
                int hiAlpha = (int) Mth.clamp(120 + wetness * 120, 90, 240);
                int bodyCol = (dropAlpha << 24) | 0x006BA6CC;
                int hiCol = (hiAlpha << 24) | 0x00E6F7FF;

                g.fill(dx - r, dy - r + 1, dx + r, dy + r - 1, bodyCol);
                g.fill(dx - r + 1, dy - r, dx + r - 1, dy + r, bodyCol);
                // Specular glint on top-left of drop
                g.fill(dx - r + 1, dy - r + 1, dx, dy, hiCol);
                // Water trickle tail when glass is very wet
                if (wetness > 0.45f && i % 3 == 0) {
                    int tailLen = (int) (r * 2.2f * wetness);
                    g.fill(dx - 1, dy + r, dx + 1, dy + r + tailLen, (dropAlpha / 2 << 24) | 0x007AB5D9);
                }
            }
        }

        // Render sweeping wiper blades when wipers are active or wet
        if (wiperAngle > 0.01f || car.getWiperMode() != Vaz2107Entity.WIPER_OFF || wetness > 0.05f) {
            float deg = -12.0f - wiperAngle * 82.0f;
            int bladeLen = Math.round(h * 0.42f);
            int[] pivotsX = new int[]{Math.round(w * 0.36f), Math.round(w * 0.68f)};
            int pivotY = h - 4;

            for (int px : pivotsX) {
                g.pose().pushPose();
                g.pose().translate(px, pivotY, 0.0f);
                g.pose().mulPose(Axis.ZP.rotationDegrees(deg));
                // Metal wiper arm + dark rubber blade
                g.fill(-3, -bladeLen, 3, 4, 0xEE181B20);
                g.fill(-1, -bladeLen, 1, 2, 0xFF4B5563);
                g.pose().popPose();
            }
        }
    }

    private static void renderDashboardHud(GuiGraphics g, Minecraft mc, Vaz2107Entity car, int w, int h) {
        int kmh = Math.round(Math.abs(car.getCurrentSpeed()) * 140.0f);
        String fuelStr = String.format(Locale.ROOT, "%.1f", car.getFuel());
        int eng = Math.round(car.getEngineHealth());
        int body = Math.round(car.getBodyHealth());

        boolean running = car.isEngineRunning();
        boolean manual = car.isManualTransmission();
        String gearLabel = manual ? Vaz2107Entity.formatGearLabel(car.getCurrentGear()) : "D/A";

        String wiperKey = switch (car.getWiperMode()) {
            case Vaz2107Entity.WIPER_MANUAL -> "hud.vaz2107.wiper_manual";
            case Vaz2107Entity.WIPER_AUTO -> "hud.vaz2107.wiper_auto";
            default -> "hud.vaz2107.wiper_off";
        };

        int panelW = 166;
        int panelH = manual ? 66 : 54;
        int x = w - panelW - 8;
        int y = h - panelH - 8;

        g.fill(x - 1, y - 1, x + panelW + 1, y + panelH + 1, 0xFF4B5563);
        g.fill(x, y, x + panelW, y + panelH, 0xCC111318);

        // Line 1: Speed + Engine On/Off
        String line1Key = running
                ? "hud.vaz2107.line1_on"
                : (manual ? "hud.vaz2107.line1_off_manual" : "hud.vaz2107.line1_off_auto");
        Component line1 = Component.translatable(line1Key, kmh, car.getEngineRpm());
        g.drawString(mc.font, line1, x + 6, y + 5, running ? 0xFF4ADE80 : 0xFFF87171, true);

        // Line 2: Transmission & Gear (+ Clutch indicator on Manual)
        Component line2;
        if (manual) {
            line2 = Component.translatable(
                    car.isClutchPressed() ? "hud.vaz2107.line2_manual_clutch" : "hud.vaz2107.line2_manual",
                    gearLabel
            );
        } else {
            line2 = Component.translatable("hud.vaz2107.line2_auto");
        }
        g.drawString(mc.font, line2, x + 6, y + 17, manual ? 0xFFFACC15 : 0xFF38BDF8, true);

        // Line 3: Fuel & Health
        Component line3 = Component.translatable("hud.vaz2107.line3", fuelStr, eng, body);
        g.drawString(mc.font, line3, x + 6, y + 29, car.getFuel() < 8.0f ? 0xFFFB923C : 0xFFE5E7EB, true);

        // Line 4: Wipers & Windshield Wetness
        int wetPct = Math.round(car.getGlassWetness() * 100.0f);
        Component line4 = Component.translatable("hud.vaz2107.line4", Component.translatable(wiperKey), wetPct);
        g.drawString(mc.font, line4, x + 6, y + 41, 0xFF93C5FD, true);

        // Line 5 (Manual hint): [I] Зажигание | [C]+[R] КПП | [V] Дворники
        if (manual) {
            Component line5 = Component.translatable("hud.vaz2107.line5_keys");
            g.drawString(mc.font, line5, x + 6, y + 53, 0xFF9CA3AF, false);
        }
    }
}
