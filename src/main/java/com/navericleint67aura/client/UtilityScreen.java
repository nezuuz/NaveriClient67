package com.navericleint67aura.client;

import java.awt.Color;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class UtilityScreen extends Screen {
    private static final int W = 320, H = 222, RADIUS = 62;
    private static final int TEXT = 0xFFF3EEFF, MUTED = 0xFF9C93B2, CARD = 0xFF201E30, TRACK = 0xFF3A364F;
    private static final int[] PRESETS = {0xAB70FF, 0xFF4D5E, 0xFF9F1C, 0xFFE14D, 0x4DFF88, 0x3DDCFF, 0x4D7CFF, 0xFFFFFF};
    private enum Drag { NONE, WHEEL, BRIGHTNESS, HITBOX, REACH, HORIZONTAL, VERTICAL }

    private static final String[] TARGETS = {"Players", "Mobs", "Hitbox"};
    private static final int MODULES = 0, FLIGHT = 1, COLOR = 2;
    private static int tab = MODULES;
    private static int target = 0; // which color the Color tab edits
    private Drag drag = Drag.NONE;
    private int x, y;
    private float hue, sat, val;

    public UtilityScreen() {
        super(Text.literal("Naveri Utilities"));
        readColor();
    }

    @Override protected void init() {
        x = (width - W) / 2;
        y = (height - H) / 2;
    }

    // ---- drawing ----

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int accent = 0xFF000000 | ClientInit.playerColor;
        rounded(ctx, x - 1, y - 1, W + 2, H + 2, 0xFF39344F);
        rounded(ctx, x, y, W, H, 0xF5131220);
        ctx.fill(x + 3, y, x + W - 3, y + 2, accent);
        ctx.drawTextWithShadow(textRenderer, "NAVERI", x + 14, y + 13, accent);
        ctx.drawTextWithShadow(textRenderer, "UTILITIES", x + 56, y + 13, MUTED);
        String[] tabs = {"Modules", "Flight", "Color"};
        for (int i = 0; i < tabs.length; i++) tab(ctx, tabs[i], x + 132 + i * 60, tab == i, accent, mouseX, mouseY);

        if (tab == COLOR) renderColor(ctx, 0xFF000000 | color());
        else if (tab == FLIGHT) renderFlight(ctx, accent);
        else renderModules(ctx, accent, mouseX, mouseY);
        ctx.drawTextWithShadow(textRenderer, "Right Alt or Esc to close", x + 14, y + H - 13, 0xFF6F6888);
    }

    private void tab(DrawContext ctx, String name, int left, boolean active, int accent, int mx, int my) {
        rounded(ctx, left, y + 8, 58, 18, active ? TRACK : inside(mx, my, left, y + 8, 58, 18) ? CARD : 0x00000000);
        ctx.drawTextWithShadow(textRenderer, name, left + 29 - textRenderer.getWidth(name) / 2, y + 13, active ? TEXT : MUTED);
        if (active) ctx.fill(left + 8, y + 24, left + 50, y + 26, accent);
    }

    private void renderModules(DrawContext ctx, int accent, int mx, int my) {
        String[] names = {"Player glow", "Mob glow", "Hitbox", "Reach", "Flight", "No fall"};
        String[] info = {
            "Outline players", "Outline mobs",
            String.format("+%.1f blocks, solo only", ClientInit.hitboxSize),
            "+" + ClientInit.extraReach + " blocks, solo only",
            "Double-tap jump, solo only",
            "No fall damage, solo only"
        };
        boolean[] on = {ClientInit.highlighter, ClientInit.mobHighlighter, ClientInit.hitbox, ClientInit.reach, ClientInit.flight, ClientInit.noFall};
        for (int i = 0; i < names.length; i++) {
            int top = cardTop(i);
            rounded(ctx, x + 10, top, W - 20, 26, inside(mx, my, x + 10, top, W - 20, 26) ? 0xFF28253B : CARD);
            if (on[i]) ctx.fill(x + 10, top + 4, x + 12, top + 22, accent);
            ctx.drawTextWithShadow(textRenderer, names[i], x + 20, top + 4, TEXT);
            ctx.drawTextWithShadow(textRenderer, info[i], x + 20, top + 15, MUTED);
            // toggle switch
            rounded(ctx, x + 276, top + 6, 26, 14, on[i] ? accent : TRACK);
            int knob = x + (on[i] ? 290 : 278);
            rounded(ctx, knob, top + 8, 10, 10, 0xFFFFFFFF);
        }
        slider(ctx, x + 180, cardTop(2) + 13, 88, (ClientInit.hitboxSize - 0.1f) / 1.9f, accent);
        slider(ctx, x + 180, cardTop(3) + 13, 88, (ClientInit.extraReach - 1) / 9f, accent);
    }

    private void renderFlight(DrawContext ctx, int accent) {
        String[] names = {"Horizontal speed", "Vertical speed"};
        float[] values = {ClientInit.horizontalSpeed, ClientInit.verticalSpeed};
        for (int i = 0; i < 2; i++) {
            int top = y + 42 + i * 58;
            rounded(ctx, x + 10, top, W - 20, 50, CARD);
            ctx.drawTextWithShadow(textRenderer, names[i], x + 20, top + 10, TEXT);
            String value = String.format("%.1fx", values[i]);
            ctx.drawTextWithShadow(textRenderer, value, x + 300 - textRenderer.getWidth(value), top + 10, MUTED);
            slider(ctx, x + 24, top + 34, 272, (values[i] - 0.5f) / 4.5f, accent);
        }
        ctx.drawTextWithShadow(textRenderer, "1.0x is normal creative flight.", x + 20, y + 166, MUTED);
        ctx.drawTextWithShadow(textRenderer, ClientInit.flight ? "Flight is on." : "Turn Flight on under Modules.", x + 20, y + 180, MUTED);
    }

    private void renderColor(DrawContext ctx, int accent) {
        int cx = wheelX(), cy = wheelY();
        for (int dy = -RADIUS; dy < RADIUS; dy += 2) {
            for (int dx = -RADIUS; dx < RADIUS; dx += 2) {
                double px = dx + 1, py = dy + 1, distance = Math.sqrt(px * px + py * py);
                if (distance > RADIUS) continue;
                float h = (float) (Math.atan2(py, px) / (Math.PI * 2));
                ctx.fill(cx + dx, cy + dy, cx + dx + 2, cy + dy + 2, Color.HSBtoRGB(h, (float) (distance / RADIUS), val));
            }
        }
        // marker on the chosen color
        int mx = cx + (int) Math.round(Math.cos(hue * Math.PI * 2) * sat * RADIUS);
        int my = cy + (int) Math.round(Math.sin(hue * Math.PI * 2) * sat * RADIUS);
        rounded(ctx, mx - 5, my - 5, 10, 10, 0xFF000000);
        rounded(ctx, mx - 4, my - 4, 8, 8, 0xFFFFFFFF);
        rounded(ctx, mx - 2, my - 2, 4, 4, accent);

        for (int i = 0; i < TARGETS.length; i++) {
            int left = x + 160 + i * 50;
            rounded(ctx, left, y + 36, 46, 16, i == target ? TRACK : CARD);
            ctx.drawTextWithShadow(textRenderer, TARGETS[i], left + 23 - textRenderer.getWidth(TARGETS[i]) / 2, y + 40, i == target ? TEXT : MUTED);
        }
        rounded(ctx, x + 160, y + 57, 146, 24, accent);
        String hex = String.format("#%06X", color());
        rounded(ctx, x + 206, y + 62, 54, 14, 0xC0000000);
        ctx.drawTextWithShadow(textRenderer, hex, x + 233 - textRenderer.getWidth(hex) / 2, y + 65, TEXT);

        ctx.drawTextWithShadow(textRenderer, "Brightness", x + 160, y + 86, MUTED);
        slider(ctx, x + 160, y + 102, 146, (val - 0.2f) / 0.8f, accent);

        ctx.drawTextWithShadow(textRenderer, "Presets", x + 160, y + 120, MUTED);
        for (int i = 0; i < PRESETS.length; i++) {
            int left = presetX(i), top = presetY(i);
            if (PRESETS[i] == color()) rounded(ctx, left - 2, top - 2, 34, 24, 0xFFFFFFFF);
            rounded(ctx, left, top, 30, 20, 0xFF000000 | PRESETS[i]);
        }
    }

    private void slider(DrawContext ctx, int left, int top, int w, float amount, int accent) {
        int filled = Math.round(amount * w);
        ctx.fill(left, top - 2, left + w, top + 2, TRACK);
        ctx.fill(left, top - 2, left + filled, top + 2, accent);
        rounded(ctx, left + filled - 4, top - 5, 8, 10, 0xFFFFFFFF);
    }

    /** A rectangle with its corners trimmed. */
    private static void rounded(DrawContext ctx, int left, int top, int w, int h, int color) {
        ctx.fill(left + 2, top, left + w - 2, top + 1, color);
        ctx.fill(left + 1, top + 1, left + w - 1, top + 2, color);
        ctx.fill(left, top + 2, left + w, top + h - 2, color);
        ctx.fill(left + 1, top + h - 2, left + w - 1, top + h - 1, color);
        ctx.fill(left + 2, top + h - 1, left + w - 2, top + h, color);
    }

    // ---- input ----

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        double mx = click.x(), my = click.y();
        for (int i = 0; i < 3; i++) {
            if (inside(mx, my, x + 132 + i * 60, y + 8, 58, 18)) { tab = i; return true; }
        }
        if (tab == FLIGHT) {
            if (inside(mx, my, x + 14, y + 66, 292, 18)) drag = Drag.HORIZONTAL;
            else if (inside(mx, my, x + 14, y + 124, 292, 18)) drag = Drag.VERTICAL;
        } else if (tab == COLOR) {
            for (int i = 0; i < TARGETS.length; i++) {
                if (inside(mx, my, x + 160 + i * 50, y + 36, 46, 16)) { target = i; readColor(); return true; }
            }
            if (Math.hypot(mx - wheelX(), my - wheelY()) <= RADIUS + 3) drag = Drag.WHEEL;
            else if (inside(mx, my, x + 154, y + 95, 158, 14)) drag = Drag.BRIGHTNESS;
            for (int i = 0; i < PRESETS.length; i++) {
                if (inside(mx, my, presetX(i), presetY(i), 30, 20)) { setColor(PRESETS[i]); readColor(); return true; }
            }
        } else {
            if (inside(mx, my, x + 174, cardTop(2) + 4, 100, 18)) drag = Drag.HITBOX;
            else if (inside(mx, my, x + 174, cardTop(3) + 4, 100, 18)) drag = Drag.REACH;
            else if (inside(mx, my, x + 10, cardTop(0), W - 20, 26)) ClientInit.highlighter = !ClientInit.highlighter;
            else if (inside(mx, my, x + 10, cardTop(1), W - 20, 26)) ClientInit.mobHighlighter = !ClientInit.mobHighlighter;
            else if (inside(mx, my, x + 10, cardTop(2), W - 20, 26)) ClientInit.hitbox = !ClientInit.hitbox;
            else if (inside(mx, my, x + 10, cardTop(3), W - 20, 26)) ClientInit.reach = !ClientInit.reach;
            else if (inside(mx, my, x + 10, cardTop(4), W - 20, 26)) ClientInit.flight = !ClientInit.flight;
            else if (inside(mx, my, x + 10, cardTop(5), W - 20, 26)) ClientInit.noFall = !ClientInit.noFall;
        }
        update(mx, my);
        return true;
    }

    @Override public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        update(click.x(), click.y());
        return drag != Drag.NONE;
    }

    @Override public boolean mouseReleased(Click click) {
        drag = Drag.NONE;
        return true;
    }

    @Override public boolean keyPressed(KeyInput input) {
        if (ClientInit.open.matchesKey(input)) { close(); return true; }
        return super.keyPressed(input);
    }

    private void update(double mx, double my) {
        switch (drag) {
            case WHEEL -> {
                double dx = mx - wheelX(), dy = my - wheelY();
                hue = (float) (Math.atan2(dy, dx) / (Math.PI * 2));
                if (hue < 0) hue += 1;
                sat = (float) Math.min(1, Math.hypot(dx, dy) / RADIUS);
                setColor(Color.HSBtoRGB(hue, sat, val));
            }
            case BRIGHTNESS -> {
                val = 0.2f + 0.8f * fraction(mx, x + 160, 146);
                setColor(Color.HSBtoRGB(hue, sat, val));
            }
            case HITBOX -> ClientInit.hitboxSize = (1 + Math.round(fraction(mx, x + 180, 88) * 19)) / 10f;
            case REACH -> ClientInit.extraReach = 1 + Math.round(fraction(mx, x + 180, 88) * 9);
            case HORIZONTAL -> ClientInit.horizontalSpeed = (5 + Math.round(fraction(mx, x + 24, 272) * 45)) / 10f;
            case VERTICAL -> ClientInit.verticalSpeed = (5 + Math.round(fraction(mx, x + 24, 272) * 45)) / 10f;
            case NONE -> { }
        }
    }

    // ---- helpers ----

    private void readColor() {
        int rgb = color();
        float[] hsv = Color.RGBtoHSB((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, null);
        hue = hsv[0]; sat = hsv[1]; val = Math.max(0.2f, hsv[2]);
    }
    private static int color() {
        return target == 0 ? ClientInit.playerColor : target == 1 ? ClientInit.mobColor : ClientInit.hitboxColor;
    }
    private static void setColor(int rgb) {
        rgb &= 0xFFFFFF;
        if (target == 0) ClientInit.playerColor = rgb;
        else if (target == 1) ClientInit.mobColor = rgb;
        else ClientInit.hitboxColor = rgb;
    }
    private static float fraction(double mouse, int start, int length) {
        return (float) Math.max(0, Math.min(1, (mouse - start) / length));
    }
    private static boolean inside(double mx, double my, int left, int top, int w, int h) {
        return mx >= left && mx < left + w && my >= top && my < top + h;
    }
    private int cardTop(int row) { return y + 34 + row * 28; }
    private int wheelX() { return x + 80; }
    private int wheelY() { return y + 114; }
    private int presetX(int i) { return x + 160 + (i % 4) * 38; }
    private int presetY(int i) { return y + 134 + (i / 4) * 28; }
}
