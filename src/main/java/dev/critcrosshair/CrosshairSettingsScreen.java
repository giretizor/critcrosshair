package dev.critcrosshair;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;

public class CrosshairSettingsScreen extends Screen {
    private static final int W = 200;
    private static final int H = 20;
    private static final int STEP = 24;

    private final Screen parent;

    public CrosshairSettingsScreen(Screen parent) {
        super(Text.translatable("critcrosshair.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        CritCrosshairConfig cfg = CritCrosshairConfig.get();
        int x = this.width / 2 - W / 2;
        int y = 70;

        addDrawableChild(ButtonWidget.builder(shapeLabel(cfg), btn -> {
            CritCrosshairConfig.Shape[] all = CritCrosshairConfig.Shape.values();
            cfg.shape = all[(cfg.shape.ordinal() + 1) % all.length];
            clearAndInit();
        }).dimensions(x, y, W, H).build());
        y += STEP;

        switch (cfg.shape) {
            case CROSS -> {
                addDrawableChild(new IntSlider(x, y, W, "critcrosshair.option.length", 1, 30,
                        cfg.crossLength, v -> cfg.crossLength = v));
                y += STEP;
                addDrawableChild(new IntSlider(x, y, W, "critcrosshair.option.gap", 0, 20,
                        cfg.crossGap, v -> cfg.crossGap = v));
                y += STEP;
            }
            case DOT -> {
                addDrawableChild(new IntSlider(x, y, W, "critcrosshair.option.size", 1, 12,
                        cfg.dotSize, v -> cfg.dotSize = v));
                y += STEP;
            }
            case CIRCLE -> {
                addDrawableChild(new IntSlider(x, y, W, "critcrosshair.option.radius", 2, 30,
                        cfg.circleRadius, v -> cfg.circleRadius = v));
                y += STEP;
            }
        }

        addDrawableChild(ButtonWidget.builder(critLabel(cfg), btn -> {
            cfg.critRedEnabled = !cfg.critRedEnabled;
            btn.setMessage(critLabel(cfg));
        }).dimensions(x, y, W, H).build());
        y += STEP;

        addDrawableChild(ButtonWidget.builder(Text.translatable("critcrosshair.option.reset"), btn -> {
            CritCrosshairConfig.reset();
            clearAndInit();
        }).dimensions(x, y, W, H).build());
        y += STEP;

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), btn -> close())
                .dimensions(x, y, W, H).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFFFF);

        int cx = this.width / 2;
        int cy = 44;
        context.fill(cx - 25, cy - 20, cx + 26, cy + 21, 0x88000000);
        CrosshairRenderer.draw(context, cx, cy, CritCrosshairConfig.get().baseColor);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public void removed() {
        CritCrosshairConfig.save();
    }

    private static Text shapeLabel(CritCrosshairConfig cfg) {
        return Text.translatable("critcrosshair.option.shape",
                Text.translatable("critcrosshair.shape." + cfg.shape.name().toLowerCase()));
    }

    private static Text critLabel(CritCrosshairConfig cfg) {
        return Text.translatable("critcrosshair.option.crit_red",
                Text.translatable(cfg.critRedEnabled ? "options.on" : "options.off"));
    }

    private static class IntSlider extends SliderWidget {
        private final String key;
        private final int min;
        private final int max;
        private final IntConsumer setter;

        IntSlider(int x, int y, int width, String key, int min, int max, int current, IntConsumer setter) {
            super(x, y, width, H, Text.empty(), (current - min) / (double) (max - min));
            this.key = key;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        private int intValue() {
            return min + (int) Math.round(this.value * (max - min));
        }

        @Override
        protected void updateMessage() {
            if (key == null) return;
            setMessage(Text.translatable(key, intValue()));
        }

        @Override
        protected void applyValue() {
            setter.accept(intValue());
        }
    }
}
