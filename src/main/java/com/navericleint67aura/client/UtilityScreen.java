package com.navericleint67aura.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class UtilityScreen extends Screen {
    private final boolean settings;
    private int x, y;
    public UtilityScreen(boolean settings) {
        super(Text.literal("Naveri Utilities"));
        this.settings = settings;
    }
    private ButtonWidget button(String text, int x, int y, int w, Runnable action) {
        return ButtonWidget.builder(Text.literal(text), b -> action.run())
            .dimensions(x, y, w, 20).build();
    }
    @Override protected void init() {
        x = width / 2 - 150; y = height / 2 - 105;
        if (!settings) {
            addDrawableChild(button(ClientInit.highlighter ? "Enabled" : "Disabled", x+186,y+72,94, () -> {
                ClientInit.highlighter = !ClientInit.highlighter;
                clearAndInit();
            }));
            addDrawableChild(button("Color settings",x+20,y+105,260, () -> client.setScreen(new UtilityScreen(true))));
        } else {
            addDrawableChild(button("Red -",x+20,y+62,125, () -> { ClientInit.red=Math.max(0,ClientInit.red-16); }));
            addDrawableChild(button("Red +",x+155,y+62,125, () -> { ClientInit.red=Math.min(255,ClientInit.red+16); }));
            addDrawableChild(button("Green -",x+20,y+86,125, () -> { ClientInit.green=Math.max(0,ClientInit.green-16); }));
            addDrawableChild(button("Green +",x+155,y+86,125, () -> { ClientInit.green=Math.min(255,ClientInit.green+16); }));
            addDrawableChild(button("Blue -",x+20,y+110,125, () -> { ClientInit.blue=Math.max(0,ClientInit.blue-16); }));
            addDrawableChild(button("Blue +",x+155,y+110,125, () -> { ClientInit.blue=Math.min(255,ClientInit.blue+16); }));
            addDrawableChild(button("Reset violet",x+20,y+138,125, () -> { ClientInit.red=171; ClientInit.green=112; ClientInit.blue=255; }));
            addDrawableChild(button("Back",x+155,y+138,125, () -> client.setScreen(new UtilityScreen(false))));
        }
    }
    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(x,y,x+300,y+210,0xF0141422);
        ctx.fill(x,y,x+300,y+3,0xFFAB70FF);
        ctx.fill(x+12,y+43,x+288,y+44,0xFF373348);
        ctx.drawTextWithShadow(textRenderer,"NAVERI / UTILITIES",x+20,y+15,0xFFE9DCFF);
        ctx.drawTextWithShadow(textRenderer,settings ? "Highlighter / Color" : "Modules",x+20,y+31,0xFFAD9DC7);
        if (!settings) {
            ctx.fill(x+14,y+60,x+286,y+100,0xFF252338);
            ctx.drawTextWithShadow(textRenderer,"Highlighter",x+24,y+77,0xFFF3EEFF);
        } else {
            ctx.drawTextWithShadow(textRenderer,"RGB  "+ClientInit.red+" / "+ClientInit.green+" / "+ClientInit.blue,x+20,y+48,0xFFFFFFFF);
            ctx.fill(x+20,y+168,x+280,y+181,0xFF000000 | ClientInit.color());
        }
        ctx.drawTextWithShadow(textRenderer,"Right Alt to close",x+20,y+193,0xFF9C93B2);
        super.render(ctx,mouseX,mouseY,delta);
    }
}
