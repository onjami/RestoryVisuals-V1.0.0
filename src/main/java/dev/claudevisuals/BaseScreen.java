package dev.claudevisuals;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Координаты в пикселях, u = 1 при высоте окна 1080. */
public abstract class BaseScreen extends Screen {
    protected int w, h, mx, my;
    protected float u, dt;
    private long last;

    protected BaseScreen() { super(Text.literal("Claude Visuals")); }

    protected int px(double v) { return (int) Math.round(v * u); }

    protected boolean over(int x, int y, int bw, int bh) { return mx >= x && mx < x + bw && my >= y && my < y + bh; }

    /** Плавное приближение к цели, не зависит от FPS. */
    protected float ease(float value, float target, float speed) {
        return value + (target - value) * (1 - (float) Math.exp(-speed * dt));
    }

    protected void background(DrawContext c) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, Draw.BG, 0, 0, 0f, 0f, w, h, 1920, 1080, 1920, 1080);
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        float s = (float) client.getWindow().getScaleFactor();
        w = client.getWindow().getFramebufferWidth();
        h = client.getWindow().getFramebufferHeight();
        u = Math.min(h / 1080f, w / 1280f);
        mx = (int) (mouseX * s);
        my = (int) (mouseY * s);
        long now = System.nanoTime();
        dt = last == 0 ? 0.016f : Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        before(c);
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1 / s, 1 / s);
        draw(c);
        c.getMatrices().popMatrix();
        Draw.alpha = 1;
    }

    protected void before(DrawContext c) { }
    protected abstract void draw(DrawContext c);
    protected abstract void click();

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        float s = (float) client.getWindow().getScaleFactor();
        mx = (int) (click.x() * s);
        my = (int) (click.y() * s);
        click();
        return true;
    }
}
