package dev.critcrosshair;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;

public final class CrosshairRenderer {
    private CrosshairRenderer() {}

    /** Вызывается из HudElement вместо ванильного прицела. */
    public static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !client.options.getPerspective().isFirstPerson()) return;

        CritCrosshairConfig cfg = CritCrosshairConfig.get();
        int color = (cfg.critRedEnabled && isCritReady(client.player))
                ? CritCrosshairConfig.CRIT_COLOR
                : cfg.baseColor;

        draw(context, context.getScaledWindowWidth() / 2, context.getScaledWindowHeight() / 2, color);
    }

    public static boolean isCritReady(ClientPlayerEntity p) {
        return p.getAttackCooldownProgress(0.5f) >= 1.0f
                && !p.isOnGround()
                && p.fallDistance > 0.0f
                && !p.isTouchingWater()
                && !p.isClimbing()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS);
    }

    /** Рисует прицел с центром в (cx, cy). Используется и в HUD, и в превью меню. */
    public static void draw(DrawContext ctx, int cx, int cy, int color) {
        CritCrosshairConfig cfg = CritCrosshairConfig.get();
        switch (cfg.shape) {
            case CROSS -> {
                int g = cfg.crossGap;
                int l = cfg.crossLength;
                ctx.fill(cx - g - l, cy, cx - g, cy + 1, color);
                ctx.fill(cx + 1 + g, cy, cx + 1 + g + l, cy + 1, color);
                ctx.fill(cx, cy - g - l, cx + 1, cy - g, color);
                ctx.fill(cx, cy + 1 + g, cx + 1, cy + 1 + g + l, color);
            }
            case DOT -> {
                int s = cfg.dotSize;
                int x0 = cx - s / 2;
                int y0 = cy - s / 2;
                ctx.fill(x0, y0, x0 + s, y0 + s, color);
            }
            case CIRCLE -> drawCircle(ctx, cx, cy, cfg.circleRadius, color);
        }
    }

    private static void drawCircle(DrawContext ctx, int cx, int cy, int r, int color) {
        int x = r;
        int y = 0;
        int err = 1 - r;
        while (x >= y) {
            plot(ctx, cx + x, cy + y, color);
            plot(ctx, cx - x, cy + y, color);
            plot(ctx, cx + x, cy - y, color);
            plot(ctx, cx - x, cy - y, color);
            plot(ctx, cx + y, cy + x, color);
            plot(ctx, cx - y, cy + x, color);
            plot(ctx, cx + y, cy - x, color);
            plot(ctx, cx - y, cy - x, color);
            y++;
            if (err < 0) {
                err += 2 * y + 1;
            } else {
                x--;
                err += 2 * (y - x) + 1;
            }
        }
    }

    private static void plot(DrawContext ctx, int x, int y, int color) {
        ctx.fill(x, y, x + 1, y + 1, color);
    }
}
